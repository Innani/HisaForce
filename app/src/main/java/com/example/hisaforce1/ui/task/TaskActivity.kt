package com.example.hisaforce1.ui.task

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatSpinner
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.size
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.bumptech.glide.Glide
import com.chinalwb.slidetoconfirmlib.ISlideListener
import com.chinalwb.slidetoconfirmlib.SlideToConfirm
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.FakegpsEntity
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.data.local.entity.TaskEntity
import com.example.hisaforce1.databinding.ActivityTaskBinding
import com.example.hisaforce1.ui.catatan.CatatanActivity
import com.example.hisaforce1.ui.catatan.CatatanEntity
import com.example.hisaforce1.ui.dashboard.FakegpsViewModel
import com.example.hisaforce1.ui.kategori.KategoriActivity
import com.example.hisaforce1.ui.kategori.KategoriViewModel
import com.example.hisaforce1.ui.kategori.TaskViewModel
import com.example.hisaforce1.utils.Converters
import com.example.hisaforce1.viewmodel.ViewModelFactory
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.tasks.Task
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import id.zelory.compressor.constraint.destination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*


class TaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskBinding

    private lateinit var inputLay: View

    private lateinit var taskViewModel: TaskViewModel
    private lateinit var taskDataViewModel: TaskDataViewModel
//    private var taskList: ArrayList<TaskEntity> = ArrayList()

//    private var taskCounter: Int = 0
    private lateinit var menu: Menu

    private var katId: Int = 0
    private var katNama: String = ""
    private var gerai: String = ""
    private var kategori: String = ""
    private var tgl: String = ""
    private var cekinId: Int = 0

    private lateinit var rg: RadioGroup
    private lateinit var dropdown: AppCompatSpinner

    private lateinit var jawabanViewModel: JawabanViewModel
    private lateinit var fakegpsViewModel: FakegpsViewModel
    private lateinit var kategoriViewModel: KategoriViewModel

    private var requestingLocationUpdates: Boolean = true
    private val REQUESTING_LOCATION_UPDATES_KEY: String = "LOCATION_UPDATES"
    val REQUEST_CHECK_SETTINGS = 4
    private val REQUIRED_PERMISSIONS =
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    private val REQUEST_CAMERA_CODE_PERMISSIONS = 10

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    lateinit var locationRequest: LocationRequest
    lateinit var myLocation: Location

    private var tipeTask: Int = 0

    private lateinit var ibFoto1: Button
//    private lateinit var taskDataViewModel.ivFoto1.value!!: ImageView

    private var isFakeGps = false

    private lateinit var savedInstanceState: Bundle

    companion object {
        var catatanList: ArrayList<CatatanEntity> = ArrayList()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            this.savedInstanceState = savedInstanceState
        }
        binding = ActivityTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initActionBar()

        initViewModel()

        initLokasi()

        initView()
    }

//    override fun onSaveInstanceState(outState: Bundle, outPersistentState: PersistableBundle) {
//        super.onSaveInstanceState(outState, outPersistentState)
//
//        outState.putString("jawaban", "test")
//    }

    private fun initView() {

//        val nameObserver = Observer<String> { newName ->
//            // Update the UI, in this case, a TextView.
//            val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
//            inputSingle.setText(newName)
//        }
//
//            // Observe the LiveData, passing in this activity as the LifecycleOwner and the observer.
//        taskDataViewModel.currentName.observe(this, nameObserver)

//        if (taskDataViewModel.taskCounter.value == null) {
//            taskDataViewModel.setTaskCounter(0)
//        }
        if (taskDataViewModel.currentPhotoPath.value == null) {
            taskDataViewModel.setCurrentPhotoPath("")
        }
        if (taskDataViewModel.currentPhotoPath1.value == null) {
            taskDataViewModel.setCurrentPhotoPath1("")
        }
        if (taskDataViewModel.taskList.value == null) {
            taskDataViewModel.setTaskList0()
        }
        if (taskDataViewModel.noList.value == null) {
            taskDataViewModel.setNoList0()
        }



    }

    private fun initLokasi() {
        if (allPermissionsGranted()) {
            initLocation()
        } else {
            ActivityCompat.requestPermissions(
                this, REQUIRED_PERMISSIONS, REQUEST_CAMERA_CODE_PERMISSIONS
            )
        }

        locationRequest = LocationRequest.create()
            ?.apply {
                interval = 1000
                fastestInterval = 500
                priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            }!!
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            baseContext, it
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun initViewModel() {

        katId = intent.extras!!.getInt("kategori_id")

        taskViewModel = obtainViewModelTask(this)
        taskDataViewModel = obtainViewModelTaskData(this)

        try {
            if (taskDataViewModel.taskCounter.value == null) {

                val sharedPref = getSharedPreferences(
                    getString(R.string.preference_login), Context.MODE_PRIVATE
                )
                val katTemp = sharedPref.getInt("kat_temp", -1)
                val geraiTemp = sharedPref.getString("gerai_temp", "")
                if (katTemp == katId && geraiTemp == gerai) {
                    val dialogView =
                        layoutInflater.inflate(R.layout.dialog_reload, null)

                    val btYa = dialogView.findViewById<Button>(R.id.bt_ya)
                    val btBatal = dialogView.findViewById<Button>(R.id.bt_batal)

                    val dialogLanjut = AlertDialog.Builder(this)
                        .setView(dialogView)
                        .setCancelable(false)
                        .create()
                    dialogLanjut.show()

                    btBatal.setOnClickListener {
                        dialogLanjut.dismiss()
                        val sharedPref = getSharedPreferences(
                            getString(R.string.preference_login), Context.MODE_PRIVATE
                        )
                        with(sharedPref.edit()) {
                            putInt("kat_temp", -1)
                            commit()
                        }
                        taskViewModel.getAllTask(katId).observe(this, noteObserver)
                    }

                    btYa.setOnClickListener {
                        dialogLanjut.dismiss()

                        val taskCounter = sharedPref.getInt("task_counter", 0)
                        val taskListString = sharedPref.getString("task_list", "")
                        val taskList = Converters.fromStringTask(taskListString)

                        taskDataViewModel.setTaskCounter(taskCounter)
                        taskDataViewModel.setTaskListArray(taskList)

//                        val taskCounter = taskDataViewModel.taskCounter.value!!
                        val taskString = Converters.fromArrayListTask(taskDataViewModel.taskList.value!!)

                        val sharedPref = getSharedPreferences(
                            getString(R.string.preference_login), Context.MODE_PRIVATE
                        )
                        with(sharedPref.edit()) {
                            putString("task_list", taskString)
                            putInt("task_counter", taskCounter)
                            putInt("kat_temp", katId)
                            putString("gerai_temp", gerai)
                            putInt("cekin_temp", cekinId)
                            commit()
                        }

                        showTask(taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!])
                    }
                } else {
                    taskViewModel.getAllTask(katId).observe(this, noteObserver)
                }

            } else {

                val taskCounter = taskDataViewModel.taskCounter.value!!
                val taskString = Converters.fromArrayListTask(taskDataViewModel.taskList.value!!)

                val sharedPref = getSharedPreferences(
                    getString(R.string.preference_login), Context.MODE_PRIVATE
                )
                with(sharedPref.edit()) {
                    putString("task_list", taskString)
                    putInt("task_counter", taskCounter)
                    putInt("kat_temp", katId)
                    putString("gerai_temp", gerai)
                    putInt("cekin_temp", cekinId)
                    commit()
                }

                showTask(taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!])
            }
        } catch(e: java.lang.Exception) {
            Log.e("hisaforce", e.toString())
        }

        jawabanViewModel = obtainViewModelJawaban(this)

        fakegpsViewModel = obtainViewModelFakegps(this)

        kategoriViewModel = obtainViewModelKategori(this)

    }

    private fun obtainViewModelFakegps(activity: FragmentActivity): FakegpsViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[FakegpsViewModel::class.java]
    }

    private fun obtainViewModelKategori(activity: FragmentActivity): KategoriViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[KategoriViewModel::class.java]
    }

    private val noteObserver = Observer<PagedList<TaskEntity>> { taskList ->
        if (taskList != null) {

            if (taskList.size > 0) {

                try {
//                    taskDataViewModel.setTaskList(taskList.toList() as ArrayList<TaskEntity>)
//                    if (taskDataViewModel.taskCounter.value!! == null) {
                        taskDataViewModel.setTaskList(taskList)
                        taskDataViewModel.setTaskCounter(0)
//                    }

                    val task = taskList[taskDataViewModel.taskCounter.value!!]
                    if (task != null) {
                        showTask(task)
                    }
                } catch (e: Exception) {
                    Log.e("tasklist", e.toString())
                }
            }
        }
    }

    private fun showTask(task: TaskEntity) {

        binding.layTanggal.visibility = View.GONE
        binding.layFoto.visibility = View.GONE
        binding.layInput.removeAllViews()

        if (task.isTanggal) {
            showTanggal(true)
        } else {
            showTanggal(false)
        }
        if (task.isFoto) {
            showFoto(true)
//            showVideo(true)
        } else {
            showFoto(false)
        }

        tipeTask = task.tipe.toInt()

        when (task.tipe) {
            "1" -> {
                addLayInputSingle(task)
            }
            "2" -> {
                addLayInputMultiline(task.perintah)
            }
            "3" -> {
                addLayCombobox(task.perintah, task.pilihan)
            }
            "4" -> {
                addLayCheckbox(task.perintah, task.pilihan)
            }
            "5" -> {
                addLayDropdown(task.perintah, task.pilihan)
            }
            "6" -> {
                addLayFoto(task.perintah)
            }
            "7" -> {
                addLayDate(task.perintah)
            }
            "8" -> {
                addLayTime(task.perintah)
            }
        }

        try {
            val nextItem = menu.findItem(R.id.action_next)

            if (taskDataViewModel.taskCounter.value == taskDataViewModel.taskList.value!!.size - 1) {
                nextItem.title = "Done"
            }
        } catch (e: Exception) {
            Log.e("hisaforce", e.toString())
        }

//        nextItem.setOnMenuItemClickListener {
//            initDialogNext()
//            true
//        }

    }

    private fun obtainViewModelTask(activity: FragmentActivity): TaskViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TaskViewModel::class.java]
    }

    private fun obtainViewModelTaskData(activity: FragmentActivity): TaskDataViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TaskDataViewModel::class.java]
    }

    private fun obtainViewModelJawaban(activity: FragmentActivity): JawabanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[JawabanViewModel::class.java]
    }

    init {

        catatanList = ArrayList()

//        catatanList.add(CatatanEntity(tanggal = "04-02-2022", catatan = "175.000"))
//        catatanList.add(CatatanEntity(tanggal = "03-02-2022", catatan = "267.000"))
    }

    private fun initBtData() {
        binding.btData.setOnClickListener {
            val intent = Intent(this, CatatanActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }
    }

    private fun showTanggal(showed: Boolean) {
        if (showed) {
            binding.layTanggal.visibility = View.VISIBLE
            showBtData(true)

            initTanggal(binding.tanggal)
            initBtData()

        } else {
            binding.layTanggal.visibility = View.GONE
            showBtData(false)
        }
    }

    private fun showBtData(showed: Boolean) {
        if (showed) {
            binding.btData.visibility = View.VISIBLE
        } else {
            binding.btData.visibility = View.GONE
        }
    }

    private fun showFoto(showed: Boolean) {
        if (showed) {
            binding.layFoto.visibility = View.VISIBLE
            binding.ibFoto.setOnClickListener {
                dispatchTakePictureIntent()
            }
        } else {
            binding.layFoto.visibility = View.GONE
        }
    }

    private fun showVideo(showed: Boolean) {
        if (showed) {
            binding.layFoto.visibility = View.GONE
            binding.layVideo.visibility = View.VISIBLE
            binding.ibVideo.setOnClickListener {
                pickMedia()
            }
        } else {
            binding.layVideo.visibility = View.GONE
        }
    }

    val REQUEST_IMAGE_CAPTURE = 1
    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(viewModelJob + Dispatchers.Main)

    private fun dispatchTakePictureIntent() {
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            // Ensure that there's a camera activity to handle the intent
            takePictureIntent.resolveActivity(packageManager)?.also {
                // Create the File where the photo should go
                val photoFile: File? = try {
                    createImageFile()
                } catch (ex: IOException) {
                    // Error occurred while creating the File
                    null
                }
                // Continue only if the File was successfully created
                photoFile?.also {

                    val photoURI: Uri = FileProvider.getUriForFile(
                        this,
                        "com.example.hisaforce1.fileprovider",
                        it
                    )

                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
                }
            }
        }
    }

    val REQUEST_IMAGE_CAPTURE1 = 2

    private fun dispatchTakePictureIntent1() {
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            // Ensure that there's a camera activity to handle the intent
            takePictureIntent.resolveActivity(packageManager)?.also {
                // Create the File where the photo should go
                val photoFile: File? = try {
                    createImageFile1()
                } catch (ex: IOException) {
                    // Error occurred while creating the File
                    null
                }
                // Continue only if the File was successfully created
                photoFile?.also {
                    val photoURI: Uri = FileProvider.getUriForFile(
                        this,
                        "com.example.hisaforce1.fileprovider",
                        it
                    )
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE1)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when(requestCode) {
            REQUEST_IMAGE_CAPTURE -> when(resultCode) {
                RESULT_OK -> {

                    // Compress
                    try {
                        viewModelScope.launch {
                            val file = File(taskDataViewModel.currentPhotoPath.value.toString())
                            val compressedImageFile = Compressor.compress(this@TaskActivity, file) {
                                default()
                                destination(file)
                            }

                            Log.d("fotocompress", file.length().toString())
                        }
                    } catch (e: Exception){
                        Log.d("fotocompress", e.message.toString())
                    }

                    Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                        .into(binding.ivFoto)

                }
                RESULT_CANCELED -> {
                    taskDataViewModel.setCurrentPhotoPath("")
                }
            }
            REQUEST_IMAGE_CAPTURE1 -> when(resultCode) {
                RESULT_OK -> {
                    Glide.with(this).load(taskDataViewModel.currentPhotoPath1.value)
                        .into(taskDataViewModel.ivFoto1.value!!)
                }
                RESULT_CANCELED -> {
                    taskDataViewModel.setCurrentPhotoPath1("")
                }
            }
            REQUEST_CHECK_SETTINGS -> when (resultCode) {
                Activity.RESULT_OK -> {
                    initLocation()
                }
                Activity.RESULT_CANCELED -> {
                    super.onBackPressed()
                }
            }
        }
    }

    override fun onBackPressed() {
        initBtBackTop(this)
    }

    private fun initBtBackTop(taskActivity: TaskActivity) {
        val dialogView =
            layoutInflater.inflate(R.layout.dialog_back, null)

        val btHapus = dialogView.findViewById<SlideToConfirm>(R.id.slide_to_confirm)

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        dialogLanjut.show()

        btHapus.setSlideListener(object : ISlideListener {
            override fun onSlideStart() {

            }

            override fun onSlideMove(percent: Float) {

            }

            override fun onSlideCancel() {

            }

            override fun onSlideDone() {

                val sharedPref = getSharedPreferences(
                    getString(R.string.preference_login), Context.MODE_PRIVATE
                )
                with(sharedPref.edit()) {
                    putInt("kat_temp", -1)
//                    putString("gerai_temp", "")
                    commit()
                }

                val intent = Intent(taskActivity, KategoriActivity::class.java)
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                intent.putExtra("nama", gerai)
                intent.putExtra("kategori", kategori)
                intent.putExtra("tanggal", tgl)
                intent.putExtra("cekin_id", cekinId)
                startActivity(intent)
            }
        })
    }

//    private var currentPhotoPath: String = ""
//    private var currentPhotoPath1: String = ""

    @Throws(IOException::class)
    private fun createImageFile(): File {
        // Create an image file name
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val storageDir: File = getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!
        return File.createTempFile(
            "JPEG_${timeStamp}_", /* prefix */
            ".jpg", /* suffix */
            storageDir /* directory */
        ).apply {
            // Save a file: path for use with ACTION_VIEW intents
//            currentPhotoPath = absolutePath
            taskDataViewModel.setCurrentPhotoPath(absolutePath)
        }
    }

    @Throws(IOException::class)
    private fun createImageFile1(): File {
        // Create an image file name
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val storageDir: File = getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!
        return File.createTempFile(
            "JPEG_${timeStamp}_", /* prefix */
            ".jpg", /* suffix */
            storageDir /* directory */
        ).apply {
            // Save a file: path for use with ACTION_VIEW intents
            taskDataViewModel.setCurrentPhotoPath1(absolutePath)
        }
    }

    private fun galleryAddPic() {
        Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE).also { mediaScanIntent ->
            val f = File(taskDataViewModel.currentPhotoPath.value)
            mediaScanIntent.data = Uri.fromFile(f)
            sendBroadcast(mediaScanIntent)
        }
    }

    private fun addLayInputSingle(task: TaskEntity) {
        inputLay = layoutInflater.inflate(R.layout.layout_input_single, binding.layInput, false)
        binding.layInput.addView(inputLay)

//        val layoutInputSingleBinding: LayoutInputSingleBinding = DataBindingUtil.setContentView(
//            this, R.layout.layout_input_single)
//
//        layoutInputSingleBinding.taskEntity = task
        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
        try {
            if (savedInstanceState.containsKey("jawaban_single")) {
                inputSingle.setText(savedInstanceState.getString("jawaban_single"))
            }
        } catch (e: java.lang.Exception) {
            Log.e("task", e.toString())
        }

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        layLabel.setText(task.perintah)
    }

    private fun addLayFoto(label: String) {
        inputLay = layoutInflater.inflate(R.layout.layout_input_foto, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        layLabel.setText(label)

        try {
            ibFoto1 = inputLay.findViewById<Button>(R.id.ib_foto1)
            taskDataViewModel.setIvFoto1(inputLay.findViewById<ImageView>(R.id.iv_foto1))

            if (taskDataViewModel.currentPhotoPath1.value != null)
                Glide.with(this).load(taskDataViewModel.currentPhotoPath1.value)
                    .into(taskDataViewModel.ivFoto1.value!!)

            ibFoto1.setOnClickListener {
                dispatchTakePictureIntent1()
            }
        } catch (e: Exception) {
            Log.e("foto", e.toString())
        }
    }

    private fun addLayVideo(label: String) {
        inputLay = layoutInflater.inflate(R.layout.layout_input_video, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        layLabel.setText(label)

        try {
            ibFoto1 = inputLay.findViewById<Button>(R.id.ib_foto1)
            taskDataViewModel.setIvVideo1(inputLay.findViewById<VideoView>(R.id.iv_foto1))

            if (taskDataViewModel.currentPhotoPath1.value != null)
                Glide.with(this).load(taskDataViewModel.currentPhotoPath1.value)
                    .into(taskDataViewModel.ivFoto1.value!!)

            ibFoto1.setOnClickListener {
                pickMedia()
            }
        } catch (e: Exception) {
            Log.e("video", e.toString())
        }
    }

    // Registers a photo picker activity launcher in single-select mode.
    val pickMedia = registerForActivityResult(PickVisualMedia()) { uri ->
        // Callback is invoked after the user selects a media item or closes the
        // photo picker.
        if (uri != null) {
            Log.d("PhotoPicker", "Selected URI: $uri")
            taskDataViewModel.setCurrentVideoPath(uri.path.toString())

            val mediaController = MediaController(this)
            mediaController.setAnchorView(binding.ivVideo)
            binding.ivVideo.setMediaController(mediaController)
            binding.ivVideo.setVideoURI(uri)

            binding.ivVideo.setOnPreparedListener({ mp ->
                // Optional: set looping here if needed
                // mp.setLooping(true);
                binding.ivVideo.start()
            })

            binding.ivVideo.setOnErrorListener({ mp, what, extra ->
                true // Indicates the error was handled
            })
        } else {
            Log.d("PhotoPicker", "No media selected")
        }
    }

    private fun pickMedia() {
        // Launch the photo picker and let the user choose only videos.
        pickMedia.launch(PickVisualMediaRequest(PickVisualMedia.VideoOnly))
    }

    private fun addLayDate(label: String) {
        inputLay = layoutInflater.inflate(R.layout.layout_input_date, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        val layDate = inputLay.findViewById<EditText>(R.id.inputsingle)
        layLabel.setText(label)

        val c = Calendar.getInstance()
        layDate.setText(dateToString(c.time))

        layDate.setOnClickListener {
            c.time = stringToDate(layDate.text.toString())
            val newFragment = DatePickerFragment(layDate, c)
            newFragment.show(supportFragmentManager, "datePicker")
        }
    }

    private fun addLayTime(label: String) {
        inputLay = layoutInflater.inflate(R.layout.layout_input_date, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        val layDate = inputLay.findViewById<EditText>(R.id.inputsingle)
        layLabel.setText(label)

        val c = Calendar.getInstance()
        layDate.setText(timeToString(c.time))

        layDate.setOnClickListener {
            c.time = stringToTime(layDate.text.toString())
            val newFragment = TimePickerFragment(layDate, c)
            newFragment.show(supportFragmentManager, "datePicker")
        }
    }

    private fun addLayInputMultiline(label: String) {
        inputLay = layoutInflater.inflate(R.layout.layout_input_multiline, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        layLabel.setText(label)

        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
        try {
            if (savedInstanceState.containsKey("jawaban_single")) {
                inputSingle.setText(savedInstanceState.getString("jawaban_single"))
            }
        } catch (e: java.lang.Exception) {
            Log.e("task", e.toString())
        }
    }

    private fun addLayCombobox(perintah: String, pilihan: String) {
        val inputLay = layoutInflater.inflate(R.layout.layout_combobox, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        layLabel.setText(perintah)

        rg = inputLay.findViewById<RadioGroup>(R.id.inputsingle)

        val options = Converters.fromString1(pilihan)
        options.forEachIndexed { index, item ->
            val rb = RadioButton(this)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                rb.setTextAppearance(R.style.RadioText)
            }
            rb.setText(item)
            rb.id = index
            rg.addView(rb)
        }

        try {
            if (savedInstanceState.containsKey("jawaban_checked")) {
                rg.check(savedInstanceState.getInt("jawaban_checked"))
            }
        } catch (e: java.lang.Exception) {
            Log.e("task", e.toString())
        }
    }

    private fun addLayCheckbox(perintah: String, pilihan: String) {
        val inputLay = layoutInflater.inflate(R.layout.layout_checkbox, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        layLabel.setText(perintah)

        rg = inputLay.findViewById<RadioGroup>(R.id.inputsingle)

        val options = Converters.fromString1(pilihan)
        options.forEachIndexed { index, item ->
            val rb = CheckBox(this)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                rb.setTextAppearance(R.style.RadioText)
            }
            rb.setText(item)
            rb.id = index
            rg.addView(rb)
        }
    }

    private fun addLayDropdown(perintah: String, pilihan: String) {
        val inputLay = layoutInflater.inflate(R.layout.layout_dropdown, binding.layInput, false)
        binding.layInput.addView(inputLay)

        val layLabel = inputLay.findViewById<TextView>(R.id.label_inputsingle)
        layLabel.setText(perintah)

        dropdown = inputLay.findViewById<AppCompatSpinner>(R.id.inputsingle)

        val options = Converters.fromString1(pilihan)
        val adapter: ArrayAdapter<String> = ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            options
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dropdown.setAdapter(adapter)
    }

    private fun initActionBar() {
        katNama = intent.extras!!.getString("kategori_nama").toString()
        gerai = intent.extras!!.getString("nama").toString()
        kategori = intent.extras!!.getString("kategori").toString()
        tgl = intent.extras!!.getString("tanggal").toString()
        cekinId = intent.extras!!.getInt("cekin_id")

        supportActionBar?.title = katNama
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        initBtBackTop(this)
        return true
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.menu_next, menu)
        this.menu = menu

        val nextItem = menu.findItem(R.id.action_next)

        if (taskDataViewModel.taskCounter.value == taskDataViewModel.taskList.value!!.size - 1) {
            nextItem.title = "Done"
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        R.id.action_next -> {
            // User chose the "Settings" item, show the app settings UI...
            try {
                item.setEnabled(false)
                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                val indexTask = taskDataViewModel.taskCounter.value!!
//                inputLay = layoutInflater.inflate(R.layout.layout_input_single, binding.layInput, false)

                when (task.tipe) {
                    "1" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
//                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
//                            taskDataViewModel.shiftTaskList()
//                            val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                            item.setEnabled(true)
                            initDialogNextKosong()
                        } else if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                    "2" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
//                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
//                            taskDataViewModel.shiftTaskList()
//                            val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                            item.setEnabled(true)
                            initDialogNextKosong()
                        } else if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                    "3" -> {
                        if (rg.checkedRadioButtonId == -1) {
//                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
//                            taskDataViewModel.shiftTaskList()
//                            val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                            item.setEnabled(true)
                            initDialogNextKosong()
                        } else if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                    "4" -> {
                        val hasilPilihan: ArrayList<String> = ArrayList()
                        val options = Converters.fromString1(task.pilihan)
//                        try {
                            options.forEachIndexed { index, pilih ->
                                if (rg.size-1 >= index) {
                                    val cb: CheckBox = rg.getChildAt(index) as CheckBox
                                    if (cb.isChecked) {
                                        hasilPilihan.add(cb.text.toString())
                                    }
                                }
                            }
//                        } catch (e: java.lang.Exception) {
//                            item.setEnabled(true)
////                            initDialogGagal("Informasi", e, "841", task)
//                        }
                        if (hasilPilihan.size == 0) {
//                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
//                            taskDataViewModel.shiftTaskList()
//                            val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                            item.setEnabled(true)
                            initDialogNextKosong()
                        } else if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                    "5" -> {
                        if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                    "6" -> {
                        if (taskDataViewModel.currentPhotoPath1.value.equals("")) {
//                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
//                            taskDataViewModel.shiftTaskList()
//                            val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                            item.setEnabled(true)
                            initDialogNextKosong()
                        } else if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value.equals("")) {
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                    "7" -> {
                        if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                    "8" -> {
                        if (task.isFoto) {
                            if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
//                                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT)
//                                    .show()
//                                taskDataViewModel.shiftTaskList()
//                                val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]
                                item.setEnabled(true)
                                initDialogNextKosong()
                            } else {
                                item.setEnabled(true)
                                initDialogNext(task)
                            }
                        } else {
                            item.setEnabled(true)
                            initDialogNext(task)
                        }
                    }
                }

            } catch (e: Exception) {
                item.setEnabled(true)
                initDialogGagal("Informasi", e, "930", taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!])
            }
            true
        }

        else -> {
            // If we got here, the user's action was not recognized.
            // Invoke the superclass to handle it.
            super.onOptionsItemSelected(item)
        }
    }

    private fun initDialogGagal(info: String, e: Exception, line: String, task: TaskEntity) {
        val dialogView =
            layoutInflater.inflate(R.layout.dialog_error, null)

        val btLanjut = dialogView.findViewById<Button>(R.id.bt_lanjutkan)
        val labelLanjutkan =
            dialogView.findViewById<TextView>(R.id.label_lanjutkan)
        val labelDesc =
            dialogView.findViewById<TextView>(R.id.label_desc)
        val count = taskDataViewModel.taskCounter

        labelLanjutkan.text = info
        labelDesc.text =
            "line: " + line + "\n" + "counter: " + count + "\n" + "pertanyaan: " + task.perintah + "\n" + "tipe: " + task.tipe + "\n" + e.message.toString() + "\n"  + e.toString() + e.cause.toString() + "\n"  + e.stackTrace.toString() + "\n"

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
        }
    }

    private fun initDialogNextKosong() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_data, null)

        val btYa = dialogView.findViewById<Button>(R.id.bt_ya)
        val btInput = dialogView.findViewById<Button>(R.id.bt_input)
        val labelLanjutkan = dialogView.findViewById<TextView>(R.id.label_lanjutkan)

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        dialogLanjut.show()

        btInput.text = "Tidak"

        btInput.setOnClickListener {
            dialogLanjut.cancel()
        }

        btYa.setOnClickListener {
            dialogLanjut.cancel()

            taskDataViewModel.shiftTaskList()
            val task = taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!]

            val taskCounter = taskDataViewModel.taskCounter.value!!
            val taskString = Converters.fromArrayListTask(taskDataViewModel.taskList.value!!)

            val sharedPref = getSharedPreferences(
                getString(R.string.preference_login), Context.MODE_PRIVATE
            )
            with(sharedPref.edit()) {
                putString("task_list", taskString)
                putInt("task_counter", taskCounter)
                putInt("kat_temp", katId)
                putString("gerai_temp", gerai)
                putInt("cekin_temp", cekinId)
                commit()
            }

            showTask(task)
        }

    }

    private fun initDialogNext(task: TaskEntity) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_data, null)

        val btYa = dialogView.findViewById<Button>(R.id.bt_ya)
        val btInput = dialogView.findViewById<Button>(R.id.bt_input)
        val labelLanjutkan = dialogView.findViewById<TextView>(R.id.label_lanjutkan)

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        dialogLanjut.show()

        var isValidate = false



//        val task = taskList[taskCounter]
        if (task.isTanggal) {
            btInput.text = "Input Lagi"

            btInput.setOnClickListener {

                try {
                    savedInstanceState.putString("jawaban_single", "")
                } catch (e: Exception) {
                    Log.e("next", e.toString())
                }

                dialogLanjut.cancel()
//                val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
//                addCatatan(
//                    CatatanEntity(
//                        tanggal = binding.tanggal.text.toString(),
//                        catatan = inputSingle.text.toString()
//                    )
//                )

                if (task.isFoto) {
                    if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
                        isValidate = false
                        Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                    }
                }

//                inputLay = layoutInflater.inflate(R.layout.layout_input_single, binding.layInput, false)
                when (task.tipe) {
                    "1" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = inputSingle.text.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            inputSingle.setText("")
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                    "2" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = inputSingle.text.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            inputSingle.setText("")
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                    "3" -> {
                        if (rg.checkedRadioButtonId == -1) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            val idRgCek = rg.checkedRadioButtonId
                            val rb: RadioButton = rg.getChildAt(idRgCek) as RadioButton
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = rb.text.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            rg.clearCheck()
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                    "4" -> {
                        val hasilPilihan: ArrayList<String> = ArrayList()
                        val options = Converters.fromString1(task.pilihan)
                        try {
                            options.forEachIndexed { index, pilih ->
                                if (rg.size - 1 >= index) {
                                    val cb: CheckBox = rg.getChildAt(index) as CheckBox
                                    if (cb.isChecked) {
                                        hasilPilihan.add(cb.text.toString())
                                    }
                                }
                            }
                        } catch (e: java.lang.Exception) {
                            initDialogGagal("Informasi", e, "1106", task)
                        }
                        if (hasilPilihan.size == 0) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = Converters.fromArrayList1(hasilPilihan),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            rg.clearCheck()
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                    "5" -> {
                        isValidate = true
                        addCatatan(
                            CatatanEntity(
                                tanggal = binding.tanggal.text.toString(),
                                catatan = dropdown.selectedItem.toString(),
                                foto = taskDataViewModel.currentPhotoPath.value!!
                            )
                        )
                        dropdown.setSelection(0)
                        taskDataViewModel.setCurrentPhotoPath("")
                        Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                            .into(binding.ivFoto)
                    }
                    "6" -> {
                        if (taskDataViewModel.currentPhotoPath1.value!!.equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = taskDataViewModel.currentPhotoPath1.value!!,
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            taskDataViewModel.setCurrentPhotoPath1("")
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                    "7" -> {
                        isValidate = true
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        addCatatan(
                            CatatanEntity(
                                tanggal = binding.tanggal.text.toString(),
                                catatan = inputSingle.text.toString(),
                                foto = taskDataViewModel.currentPhotoPath.value!!
                            )
                        )
                        val c = Calendar.getInstance()
                        inputSingle.setText(dateToString(c.time))
                        taskDataViewModel.setCurrentPhotoPath("")
                        Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                            .into(binding.ivFoto)
                    }
                    "8" -> {
                        isValidate = true
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        addCatatan(
                            CatatanEntity(
                                tanggal = binding.tanggal.text.toString(),
                                catatan = inputSingle.text.toString(),
                                foto = taskDataViewModel.currentPhotoPath.value!!
                            )
                        )
                        val c = Calendar.getInstance()
                        inputSingle.setText(timeToString(c.time))
                        taskDataViewModel.setCurrentPhotoPath("")
                        Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                            .into(binding.ivFoto)
                    }
                }
            }
        } else {
            btInput.text = "Tidak"

            btInput.setOnClickListener {
                dialogLanjut.cancel()
            }
        }

        if (taskDataViewModel.taskCounter.value!! == taskDataViewModel.taskList.value!!.size - 1) {
            labelLanjutkan.text = "Selesai ?"

            btYa.setOnClickListener {
                dialogLanjut.cancel()

                try {
                    savedInstanceState.putString("jawaban_single", "")
                } catch (e: Exception) {
                    Log.e("next", e.toString())
                }

                val c = Calendar.getInstance()
                task.tanggal = dateToString(c.time)
                task.jam = timeToString(c.time)
                if (myLocation != null) {
                    task.lat = myLocation.latitude.toString()
                    task.lon = myLocation.longitude.toString()
                }

                if (task.isFoto) {
                    if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
                        isValidate = false
                        Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                    }
                }

//                Toast.makeText(this, task.tipe, Toast.LENGTH_SHORT).show()
//                inputLay = layoutInflater.inflate(R.layout.layout_input_single, binding.layInput, false)
                when (task.tipe) {
                    "1" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = inputSingle.text.toString(),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = inputSingle.text.toString()
                                task.foto = taskDataViewModel.currentPhotoPath.value!!
                            }
                        }
                    }
                    "2" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = inputSingle.text.toString(),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = inputSingle.text.toString()
                                task.foto = taskDataViewModel.currentPhotoPath.value!!
                            }
                        }
                    }
                    "3" -> {
                        if (rg.checkedRadioButtonId == -1) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            val idRgCek = rg.checkedRadioButtonId
                            val rb: RadioButton = rg.getChildAt(idRgCek) as RadioButton
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = rb.text.toString(),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = rb.text.toString()
                                task.foto = taskDataViewModel.currentPhotoPath.value!!
                            }
                        }
                    }
                    "4" -> {
                        val hasilPilihan: ArrayList<String> = ArrayList()
                        val options = Converters.fromString1(task.pilihan)
                        try {
                            options.forEachIndexed { index, pilih ->
                                if (rg.size-1 >= index) {
                                    val cb: CheckBox = rg.getChildAt(index) as CheckBox
                                    if (cb.isChecked) {
                                        hasilPilihan.add(cb.text.toString())
                                    }
                                }
                            }
                        } catch (e: java.lang.Exception) {
                            initDialogGagal("Informasi", e, "1314", task)
                        }

                        if (hasilPilihan.size == 0) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = Converters.fromArrayList1(hasilPilihan),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = Converters.fromArrayList1(hasilPilihan)
                                task.foto = taskDataViewModel.currentPhotoPath.value!!
                            }
                        }
                    }
                    "5" -> {
                        isValidate = true
                        if (task.isTanggal) {
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = dropdown.selectedItem.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            task.jawaban = Converters.fromArrayList(catatanList)
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        } else {
                            task.jawaban = dropdown.selectedItem.toString()
                            task.foto = taskDataViewModel.currentPhotoPath.value!!
                        }
                    }
                    "6" -> {
                        if (taskDataViewModel.currentPhotoPath1.value!!.equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = taskDataViewModel.currentPhotoPath1.value!!,
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = taskDataViewModel.currentPhotoPath1.value!!
                                task.foto = taskDataViewModel.currentPhotoPath.value!!
                            }
                        }
                    }
                    "7" -> {
                        isValidate = true
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (task.isTanggal) {
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = inputSingle.text.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            task.jawaban = Converters.fromArrayList(catatanList)
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        } else {
                            task.jawaban = inputSingle.text.toString()
                            task.foto = taskDataViewModel.currentPhotoPath.value!!
                        }
                    }
                    "8" -> {
                        isValidate = true
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (task.isTanggal) {
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = inputSingle.text.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            task.jawaban = Converters.fromArrayList(catatanList)
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        } else {
                            task.jawaban = inputSingle.text.toString()
                            task.foto = taskDataViewModel.currentPhotoPath.value!!
                        }
                    }
                }

//                if (task.isTanggal) {
//
//                    val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
//                    addCatatan(
//                        CatatanEntity(
//                            tanggal = binding.tanggal.text.toString(),
//                            catatan = inputSingle.text.toString()
//                        )
//                    )
//                    task.jawaban = Converters.fromArrayList(catatanList)
//                } else {
//                    val idRgCek = rg.checkedRadioButtonId
//                    val rb: RadioButton = rg.getChildAt(idRgCek) as RadioButton
//                    task.jawaban = rb.text.toString()
//                    task.foto = currentPhotoPath
//                }

                if (isValidate) {
                    for (item in taskDataViewModel.taskList.value!!) {
                        val jawabanEntity =
                            JawabanEntity(
                                taskId = item.id,
                                cekinId = cekinId,
                                tanggal = item.tanggal,
                                jam = item.jam,
                                lat = item.lat,
                                lon = item.lon,
                                perintah = item.perintah,
                                jawaban = item.jawaban,
                                foto = item.foto,
                                tipe = item.tipe,
                                isTanggal = item.isTanggal,
                                isFoto = item.isFoto,
                                status = "Belum dikirim"
                            )

                        jawabanViewModel.insert(jawabanEntity)
//                        jawabanViewModel.updateKunjungan(cekinId)
                    }

                    kategoriViewModel.updateIsiKategori(katId)

                    val sharedPref = getSharedPreferences(
                        getString(R.string.preference_login), Context.MODE_PRIVATE
                    )
                    with(sharedPref.edit()) {
                        putInt("kat_temp", -1)
                        putString("gerai_temp", gerai)
                        putInt("cekin_temp", cekinId)
                        commit()
                    }

                    val intent = Intent(this, KategoriActivity::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    intent.putExtra("nama", gerai)
                    intent.putExtra("kategori", kategori)
                    intent.putExtra("tanggal", tgl)
                    intent.putExtra("cekin_id", cekinId)
                    startActivity(intent)
                }
            }
        } else {

            btYa.setOnClickListener {
                dialogLanjut.cancel()

                try {
                    savedInstanceState.putString("jawaban_single", "")
                } catch (e: Exception) {
                    Log.e("next", e.toString())
                }

                val c = Calendar.getInstance()
                task.tanggal = dateToString(c.time)
                task.jam = timeToString(c.time)
                if (myLocation != null) {
                    task.lat = myLocation.latitude.toString()
                    task.lon = myLocation.longitude.toString()
                }

                if (task.isFoto) {
                    if (taskDataViewModel.currentPhotoPath.value!!.equals("")) {
                        isValidate = false
                        Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                    }
                }

//                Toast.makeText(this, task.tipe, Toast.LENGTH_SHORT).show()
//                inputLay = layoutInflater.inflate(R.layout.layout_input_single, binding.layInput, false)
                when (task.tipe) {
                    "1" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = inputSingle.text.toString(),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)

                                catatanList = ArrayList()
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = inputSingle.text.toString()
                                task.foto = taskDataViewModel.currentPhotoPath.value!!

                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            }
                        }
                    }
                    "2" -> {
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (inputSingle.text.toString().equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = inputSingle.text.toString(),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)

                                catatanList = ArrayList()
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = inputSingle.text.toString()
                                task.foto = taskDataViewModel.currentPhotoPath.value!!

                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            }
                        }
                    }
                    "3" -> {
                        if (rg.checkedRadioButtonId == -1) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            val idRgCek = rg.checkedRadioButtonId
                            val rb: RadioButton = rg.getChildAt(idRgCek) as RadioButton
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = rb.text.toString(),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                catatanList = ArrayList()
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = rb.text.toString()
                                task.foto = taskDataViewModel.currentPhotoPath.value!!
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            }
                        }
                    }
                    "4" -> {
                        val hasilPilihan: ArrayList<String> = ArrayList()
                        val options = Converters.fromString1(task.pilihan)
                        try {
                            options.forEachIndexed { index, pilih ->
                                if (rg.size-1 >= index) {
                                    val cb: CheckBox = rg.getChildAt(index) as CheckBox
                                    if (cb.isChecked) {
                                        hasilPilihan.add(cb.text.toString())
                                    }
                                }
                            }
                        } catch (e: java.lang.Exception) {
                            initDialogGagal("Informasi", e, "1604", task)
                        }
                        if (hasilPilihan.size == 0) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = Converters.fromArrayList1(hasilPilihan),
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                catatanList = ArrayList()
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                task.jawaban = Converters.fromArrayList1(hasilPilihan)
                                task.foto = taskDataViewModel.currentPhotoPath.value!!
                                taskDataViewModel.setCurrentPhotoPath("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            }
                        }
                    }
                    "5" -> {
                        isValidate = true
                        if (task.isTanggal) {
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = dropdown.selectedItem.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            task.jawaban = Converters.fromArrayList(catatanList)
                            catatanList = ArrayList()
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        } else {
                            task.jawaban = dropdown.selectedItem.toString()
                            task.foto = taskDataViewModel.currentPhotoPath.value!!
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                    "6" -> {
                        if (taskDataViewModel.currentPhotoPath1.value!!.equals("")) {
                            Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
                        } else {
                            isValidate = true
                            if (task.isTanggal) {
                                addCatatan(
                                    CatatanEntity(
                                        tanggal = binding.tanggal.text.toString(),
                                        catatan = taskDataViewModel.currentPhotoPath1.value!!,
                                        foto = taskDataViewModel.currentPhotoPath.value!!
                                    )
                                )
                                task.jawaban = Converters.fromArrayList(catatanList)
                                catatanList = ArrayList()
                                taskDataViewModel.setCurrentPhotoPath("")
                                taskDataViewModel.setCurrentPhotoPath1("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            } else {
                                if (taskDataViewModel.currentPhotoPath1.value != null)
                                task.jawaban = taskDataViewModel.currentPhotoPath1.value.toString()
                                if (taskDataViewModel.currentPhotoPath.value != null)
                                task.foto = taskDataViewModel.currentPhotoPath.value.toString()

                                taskDataViewModel.setCurrentPhotoPath("")
                                taskDataViewModel.setCurrentPhotoPath1("")
                                Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                    .into(binding.ivFoto)
                            }
                        }
                    }
                    "7" -> {
                        isValidate = true
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (task.isTanggal) {
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = inputSingle.text.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            task.jawaban = Converters.fromArrayList(catatanList)

                            catatanList = ArrayList()
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        } else {
                            task.jawaban = inputSingle.text.toString()
                            task.foto = taskDataViewModel.currentPhotoPath.value!!

                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                    "8" -> {
                        isValidate = true
                        val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                        if (task.isTanggal) {
                            addCatatan(
                                CatatanEntity(
                                    tanggal = binding.tanggal.text.toString(),
                                    catatan = inputSingle.text.toString(),
                                    foto = taskDataViewModel.currentPhotoPath.value!!
                                )
                            )
                            task.jawaban = Converters.fromArrayList(catatanList)

                            catatanList = ArrayList()
                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        } else {
                            task.jawaban = inputSingle.text.toString()
                            task.foto = taskDataViewModel.currentPhotoPath.value!!

                            taskDataViewModel.setCurrentPhotoPath("")
                            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                                .into(binding.ivFoto)
                        }
                    }
                }

                if (isValidate) {
                    if (taskDataViewModel.taskCounter.value!! < taskDataViewModel.taskList.value!!.size) {
                        taskDataViewModel.setTaskCounterPlus1()

                        val taskCounter = taskDataViewModel.taskCounter.value!!
                        val taskString = Converters.fromArrayListTask(taskDataViewModel.taskList.value!!)

                        val sharedPref = getSharedPreferences(
                            getString(R.string.preference_login), Context.MODE_PRIVATE
                        )
                        with(sharedPref.edit()) {
                            putString("task_list", taskString)
                            putInt("task_counter", taskCounter)
                            putInt("kat_temp", katId)
                            putString("gerai_temp", gerai)
                            putInt("cekin_temp", cekinId)
                            commit()
                        }

                        showTask(taskDataViewModel.taskList.value!![taskDataViewModel.taskCounter.value!!])
                    }
                }
            }
        }
    }

    fun addCatatan(catatanEntity: CatatanEntity) {
        catatanList.add(
            CatatanEntity(
                tanggal = catatanEntity.tanggal,
                catatan = catatanEntity.catatan,
                foto = catatanEntity.foto
            )
        )
    }

    private fun initTanggal(etTanggal: EditText) {
        val c = Calendar.getInstance()
        etTanggal.setText(dateToString(c.time))

        etTanggal.setOnClickListener {
            c.time = stringToDate(etTanggal.text.toString())
            val newFragment = DatePickerFragment(etTanggal, c)
            newFragment.show(supportFragmentManager, "datePicker")
        }
    }

    fun dateToString(date: Date): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        return dateFormat.format(date)
    }

    fun stringToDate(date: String): Date {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        return dateFormat.parse(date)
    }

    fun timeToString(date: Date): String {
        val dateFormat = SimpleDateFormat("HH:mm")
        return dateFormat.format(date)
    }

    fun stringToTime(date: String): Date {
        val dateFormat = SimpleDateFormat("HH:mm")
        return dateFormat.parse(date)
    }

    private fun initLocation() {

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                p0 ?: return
                for (location in p0.locations) {
                    // Update UI with location data
                    // ...
                    myLocation = location

                    Log.d("LOCATION", location.toString())
                    if (myLocation.isFromMockProvider && !isFakeGps) {
                        isFakeGps = true

                        Toast.makeText(
                            this@TaskActivity,
                            "Mock GPS is detected !!!",
                            Toast.LENGTH_SHORT
                        ).show()

                        val cal = Calendar.getInstance()
                        val tgl = Converters.dateToStringTgl(cal.time)
                        val wkt = Converters.dateToStringWkt(cal.time)

                        fakegpsViewModel.insert(
                            FakegpsEntity(
                                tanggal = tgl,
                                jam = wkt,
                                lat = myLocation.latitude.toString(),
                                lon = myLocation.longitude.toString()
                            )
                        )
                    }
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                // Got last known location. In some rare situations this can be null.
                if (location == null) {
                    createLocationRequest()
                } else {
                    myLocation = location

                    Log.d("LOCATION", location.toString())
//                    if (myLocation.isFromMockProvider()) {
//                        Toast.makeText(this, "Mock GPS is detected !!!", Toast.LENGTH_SHORT)
//                            .show()
//                    }
                }
            }
    }

    fun createLocationRequest() {

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
        val client: SettingsClient = LocationServices.getSettingsClient(this)
        val task: Task<LocationSettingsResponse> = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener { locationSettingsResponse ->
            // All location settings are satisfied. The client can initialize
            // location requests here.
            // ...
            Log.d("lokasi", "")
        }

        task.addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                // Location settings are not satisfied, but this can be fixed
                // by showing the user a dialog.
                try {
                    // Show the dialog by calling startResolutionForResult(),
                    // and check the result in onActivityResult().
                    exception.startResolutionForResult(
                        this,
                        REQUEST_CHECK_SETTINGS
                    )
                } catch (sendEx: IntentSender.SendIntentException) {
                    // Ignore the error.
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (requestingLocationUpdates) startLocationUpdates()

        if (taskDataViewModel.currentPhotoPath.value != null)
            Glide.with(this).load(taskDataViewModel.currentPhotoPath.value)
                .into(binding.ivFoto)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(REQUESTING_LOCATION_UPDATES_KEY, requestingLocationUpdates)

        try {
//            inputLay = layoutInflater.inflate(R.layout.layout_input_single, binding.layInput, false)
            when(tipeTask) {
                1 -> {
                    val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                    outState.putString("jawaban_single", inputSingle.text.toString())
                }
                2 -> {
                    val inputSingle = inputLay.findViewById<EditText>(R.id.inputsingle)
                    outState.putString("jawaban_single", inputSingle.text.toString())
                }
                3 -> {
                    if (rg.checkedRadioButtonId != -1) {
                        outState.putInt("jawaban_checked", rg.checkedRadioButtonId)
                    }
                }
            }
        } catch (e: java.lang.Exception) {
            Log.d("tes_task", e.toString())
        }

        super.onSaveInstanceState(outState)
    }

    private fun startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    null /* Looper */
                )
            } catch (e: Exception) {
//                initLocation()
            }
        }
    }

    private fun updateValuesFromBundle(savedInstanceState: Bundle?) {
        savedInstanceState ?: return

        // Update the value of requestingLocationUpdates from the Bundle.
        if (savedInstanceState.keySet().contains(REQUESTING_LOCATION_UPDATES_KEY)) {
            requestingLocationUpdates = savedInstanceState.getBoolean(
                REQUESTING_LOCATION_UPDATES_KEY
            )
        }

    }

    override fun onStop() {
        super.onStop()
        stopLocationUpdates()
    }

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults:
        IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CAMERA_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                initLocation()
            }
        }
    }
}