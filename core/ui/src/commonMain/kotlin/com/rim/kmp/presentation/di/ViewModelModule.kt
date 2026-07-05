package com.rim.kmp.presentation.di

import com.rim.kmp.presentation.ui.characters.CharactersViewModel
import com.rim.kmp.presentation.ui.episodes.EpisodesViewModel
import com.rim.kmp.presentation.ui.home.HomeViewModel
import com.rim.kmp.presentation.ui.locations.LocationsViewModel
import com.rim.kmp.presentation.ui.login.LoginViewModel
import org.koin.compose.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {

    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::CharactersViewModel)
    viewModelOf(::EpisodesViewModel)
    viewModelOf(::LocationsViewModel)
}