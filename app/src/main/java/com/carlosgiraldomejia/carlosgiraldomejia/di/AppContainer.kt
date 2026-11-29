package com.tunombre.holocron.di

import com.tunombre.holocron.data.remote.RetrofitClient
import com.tunombre.holocron.data.repository.StarWarsRepository

class AppContainer {
    val repository: StarWarsRepository by lazy {
        StarWarsRepository(RetrofitClient.api)
    }
}
