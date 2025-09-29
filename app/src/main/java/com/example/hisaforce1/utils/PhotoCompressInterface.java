package com.example.hisaforce1.utils;

public interface PhotoCompressInterface {
    void onDoneCompressing();

    void whileCompressing(String name, int quality, int size);

    void beforeCompressing(String name, int size);
}