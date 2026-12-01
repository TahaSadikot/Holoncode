package com.example.p2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.p2.models.UserProfile
import com.example.p2.ui.theme.P2Theme

@Composable
fun P3_Display(navController: NavController, profile: UserProfile) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Data Received Successfully!",
            style = TextStyle(
                color = Color(0XFF425883),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0XFFF3F4F6)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "User Profile",
                    style = TextStyle(
                        color = Color(0XFF5B6271),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0XFFE5E7EB))

                Text(
                    text = "Name:",
                    style = TextStyle(color = Color.Gray, fontSize = 12.sp)
                )
                Text(
                    text = profile.name,
                    style = TextStyle(
                        color = Color(0XFF4C5E87),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Email Address:",
                    style = TextStyle(color = Color.Gray, fontSize = 12.sp)
                )
                Text(
                    text = profile.email,
                    style = TextStyle(
                        color = Color(0XFF5B6271),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedButton(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0XFF5B6271)),
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text(
                text = "Back to Main Menu",
                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp)
            )
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun P3DisplayPreview() {
    P2Theme {
        P3_Display(
            navController = rememberNavController(),
            profile = UserProfile(name = "Test User", email = "test@example.com")
        )
    }
}