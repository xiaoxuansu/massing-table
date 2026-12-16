package com.xiaoxuansu.massingtable.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.xiaoxuansu.massingtable.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
