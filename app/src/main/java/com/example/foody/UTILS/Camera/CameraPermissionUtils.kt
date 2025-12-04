package com.example.foody.UTILS.Camera

import android.Manifest
import android.os.Build

object CameraPermissionUtils {
    fun getRequiredPermissions(): List<String> {
        return buildList {
            add(Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }
}