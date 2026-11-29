package com.tunombre.holocron

import android.app.Application
import com.tunombre.holocron.di.AppContainer

class HolocronApp : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
