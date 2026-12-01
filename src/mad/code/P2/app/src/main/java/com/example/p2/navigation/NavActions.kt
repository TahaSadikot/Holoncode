package com.example.p2.navigation

import androidx.navigation.NavController
import com.example.p2.P3DisplayRoute
import com.example.p2.P3FormRoute
import com.example.p2.models.UserProfile

/**
 * Navigates safely from the form input to the display screen,
 * completely wiping out the input screen from the back history.
 */
fun NavController.navigateToDisplayAndClearForm(userProfile: UserProfile) {
    this.navigate(P3DisplayRoute(name = userProfile.name, email = userProfile.email)) {
        popUpTo<P3FormRoute> {
            inclusive = true
        }
    }
}