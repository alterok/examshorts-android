package com.examshorts.android

import android.app.Application
import com.alterok.logutils.LogUtils
import com.alterok.logutils.LogUtils.setLogging
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ExamShortsApp : Application(){

    override fun onCreate() {
        super.onCreate()

        setLogging(BuildConfig.DEBUG)          //enable or disable the entire logging functionality. Default value is true.
            .allowVerbose(true)                     //enable or disable the verbose logging. Default value is true.
            .allowDebug(true)                       //enable or disable the debug logging. Default value is true.
            .allowInfo(true)                        //enable or disable the info logging. Default value is true.
            .allowWarning(true)                     //enable or disable the warning logging. Default value is true.
            .allowError(true)                       //enable or disable the error logging. Default value is true.
            .toLogcat()                             //prints all logging states in the logCat
    }
}

