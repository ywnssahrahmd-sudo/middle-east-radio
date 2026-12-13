package com.younis.hakam.admin

import android.app.Application
import com.younis.hakam.admin.data.Api
import com.younis.hakam.admin.data.SessionStore

class AdminApp : Application() {
    lateinit var session: SessionStore
    lateinit var api: Api

    override fun onCreate() {
        super.onCreate()
        session = SessionStore(this)
        api = Api(session)
    }
}
