package com.cprietop.portaldex

import android.app.Application
import com.cprietop.portaldex.di.AppContainer

class PortalDexApplication : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
