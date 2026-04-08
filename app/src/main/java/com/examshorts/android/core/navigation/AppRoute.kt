package com.examshorts.android.core.navigation

sealed interface AppRoute {
    data object Feed : AppRoute
    data object Filters : AppRoute
}
