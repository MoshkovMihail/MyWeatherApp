package com.example.myweatherapp.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myweatherapp.BuildConfig
import com.example.myweatherapp.R
import com.example.myweatherapp.data.local.WeatherEntity
import com.example.myweatherapp.presentation.components.StepCircleChart
import androidx.compose.ui.graphics.Color

@Composable
fun WeatherScreen(
    onWeatherClick: () -> Unit,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.logScreenOpened()
    }

    LaunchedEffect(uiState.messageResId) {
        uiState.messageResId?.let { resId ->
            snackbarHostState.showSnackbar(
                message = context.getString(resId)
            )
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val onCityNameChange = remember(viewModel) { { name: String -> viewModel.onCityNameChange(name) } }
            val onSearch = remember(viewModel, focusManager) {
                {
                    viewModel.getWeather()
                    focusManager.clearFocus()
                }
            }

            OutlinedTextField(
                value = uiState.cityName,
                onValueChange = onCityNameChange,
                label = { Text(stringResource(id = R.string.city_input_placeholder)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { onSearch() }
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSearch,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            ) {
                Text(stringResource(id = R.string.get_weather_button))
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator()
            }

            uiState.errorResId?.let { resId ->
                Text(
                    text = stringResource(id = resId),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            val onCardClick = remember(viewModel, onWeatherClick) {
                { cityName: String ->
                    viewModel.onWeatherCardClick(cityName)
                    onWeatherClick()
                }
            }

            uiState.weatherData?.let { weather ->
                WeatherCard(
                    weather = weather,
                    onClick = { onCardClick(weather.cityName) }
                )

                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Статистика по секторам",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    StepCircleChart(
                        sectorCount = 6,
                        colors = listOf(
                            Color(0xFFF44336),
                            Color(0xFF2196F3),
                            Color(0xFF4CAF50),
                            Color(0xFFFFEB3B),
                            Color(0xFF9C27B0),
                            Color(0xFF00BCD4)
                        ),
                        modifier = Modifier.size(280.dp)
                    )
                }
            }

            if (BuildConfig.DEBUG) {
                Spacer(modifier = Modifier.height(32.dp))
                HorizontalDivider()
                Text(
                    text = stringResource(R.string.debug_panel_title),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                
                Button(
                    onClick = { viewModel.testCrash() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.debug_test_crash))
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val promoText = stringResource(R.string.debug_promo)
                    val authText = stringResource(R.string.debug_auth)
                    val weatherText = stringResource(R.string.debug_weather)

                    val promoTitle = stringResource(R.string.debug_notification_title, promoText)
                    val promoMessage = stringResource(R.string.debug_notification_message, promoText)

                    val authTitle = stringResource(R.string.debug_notification_title, authText)
                    val authMessage = stringResource(R.string.debug_notification_message, authText)

                    val weatherTitle = stringResource(R.string.debug_notification_title, weatherText)
                    val weatherMessage = stringResource(R.string.debug_notification_message, weatherText)
                    Button(
                        onClick = { viewModel.simulatePush("promo", promoTitle, promoMessage) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(promoText)
                    }

                    Button(
                        onClick = { viewModel.simulatePush("auth", authTitle, authMessage) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(authText)
                    }

                    Button(
                        onClick = { viewModel.simulatePush("weather", weatherTitle, weatherMessage) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(weatherText)
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherCard(
    weather: WeatherEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = weather.cityName.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.headlineLarge)
            Text(text = "${weather.temp.toInt()}°C", style = MaterialTheme.typography.displayLarge)
            Text(text = weather.description, style = MaterialTheme.typography.bodyLarge)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(id = R.string.humidity_label), style = MaterialTheme.typography.labelMedium)
                    Text(text = "${weather.humidity}%")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(id = R.string.wind_label), style = MaterialTheme.typography.labelMedium)
                    Text(text = "${weather.windSpeed} ${stringResource(id = R.string.wind_unit)}")
                }
            }
        }
    }
}
