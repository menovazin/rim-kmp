package com.rim.droid.presentation.di

import com.rim.droid.presentation.ui.characters.CharactersViewModel
import com.rim.droid.presentation.ui.episodes.EpisodesViewModel
import com.rim.droid.presentation.ui.locations.LocationsViewModel
import com.rim.droid.presentation.ui.login.LoginViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {

    viewModelOf(::LoginViewModel)
    viewModelOf(::CharactersViewModel)
    viewModelOf(::EpisodesViewModel)
    viewModelOf(::LocationsViewModel)
}
