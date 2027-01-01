/**
 *
 * Copyright 2018-2027 Bharath Vishal G.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 **/

package com.roottools.rootchecker.activities

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.android.material.color.DynamicColors
import com.roottools.rootchecker.ConstantsUtilities.Constants
import com.roottools.rootchecker.ConstantsUtilities.RootUtilities
import com.roottools.rootchecker.R
import com.roottools.rootchecker.theme.Material3AppTheme
import com.roottools.rootchecker.theme.rooted_dark_container
import com.roottools.rootchecker.theme.rooted_dark_onContainer
import com.roottools.rootchecker.theme.rooted_light_container
import com.roottools.rootchecker.theme.rooted_light_onContainer
import kotlinx.coroutines.*

class MainActivityCompose : ComponentActivity(), CoroutineScope by MainScope() {
    private lateinit var activityContext: Context

    private var rooted: Boolean = false
    private var rootGivenBool: Boolean = false
    private var busyBoxInstalledBool: Boolean = false

    private var rootedHeaderTextVal = mutableStateOf("Your device is not Rooted")
    private var isRootedVal = mutableStateOf(false)

    private var rootedTextVal = mutableStateOf("No")
    private var rootPathTextVal = mutableStateOf("No")
    private var rootGivenTextVal = mutableStateOf("No")
    private var rootAvailableOnDeviceVal = mutableStateOf("No")
    private var busyBoxInstalledVal = mutableStateOf("No")

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            enableEdgeToEdge()
        } catch (e: Exception) {
            e.printStackTrace()
        }


        super.onCreate(savedInstanceState)

        //Applies Material dynamic theming
        try {
            DynamicColors.applyToActivityIfAvailable(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        activityContext = this

        setContent {
            Material3AppTheme {
                MainViewImplementation()
            }
        }

        getRootData()
    }

    //Kotlin Coroutine to get root data
    private fun getRootData() {
        //Coroutine
        launch(Dispatchers.Default) {
            try {
                rooted = RootUtilities.isRootAvailableOnDevice()
                rootGivenBool = RootUtilities.isRootGivenForDevice()
                busyBoxInstalledBool = RootUtilities.isBusyBoxInstalled()

                //UI Thread
                withContext(Dispatchers.Main) {
                    if (rooted) {
                        rootedHeaderTextVal.value = Constants.DEVICE_ROOTED
                        isRootedVal.value = true

                        rootedTextVal.value = Constants.YES
                        rootPathTextVal.value = RootUtilities.findBinaryLocationPath()

                        if (rootGivenBool)
                            rootGivenTextVal.value = Constants.TRUE
                        else
                            rootGivenTextVal.value = Constants.FALSE


                        if (rooted) {
                            rootGivenTextVal.value = Constants.TRUE
                            rootAvailableOnDeviceVal.value = Constants.YES
                        } else {
                            rootAvailableOnDeviceVal.value = Constants.NO
                            rootGivenTextVal.value = Constants.FALSE
                        }

                        if (busyBoxInstalledBool)
                            busyBoxInstalledVal.value = Constants.YES
                        else
                            busyBoxInstalledVal.value = Constants.NO

                    } else {
                        rootAvailableOnDeviceVal.value = Constants.NO
                        rootGivenTextVal.value = Constants.NO
                        rootPathTextVal.value = Constants.SYMBOL_HYPHEN
                        rootedTextVal.value = Constants.NO
                        busyBoxInstalledVal.value = Constants.NO
                    }
                }
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }
    }

    @Composable
    fun MainViewImplementation() {
        Scaffold(
            topBar = { TopAppBarMain() },
            containerColor = MaterialTheme.colorScheme.surface
        ) { innerPadding ->
            CardViewMain(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
            )
        }
    }

    //Top App bar composable function
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun TopAppBarMain() {
        TopAppBar(
            title = { Text("Root Checker  - Compose Activity") },
            colors = TopAppBarDefaults.topAppBarColors(
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
    }

    //Status card followed by the segmented list of root details
    @Composable
    fun CardViewMain(modifier: Modifier = Modifier) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusCard(rootedHeaderTextVal.value, isRootedVal.value)

            val details = listOf(
                "Device Rooted" to rootedTextVal.value,
                "Root Available" to rootAvailableOnDeviceVal.value,
                "Root Path" to rootPathTextVal.value,
                "Root Given" to rootGivenTextVal.value,
                "Busy Box Installed" to busyBoxInstalledVal.value
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                details.forEachIndexed { index, (description, value) ->
                    RowComponentInCard(
                        strDesc = description,
                        mutableVal = value,
                        isFirst = index == 0,
                        isLast = index == details.lastIndex
                    )
                }
            }
        }
    }

    //Prominent card whose colors follow the root status
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun StatusCard(status: String, isRooted: Boolean) {
        val colors = MaterialTheme.colorScheme
        val darkTheme = isSystemInDarkTheme()
        val rootedContainer = if (darkTheme) rooted_dark_container else rooted_light_container
        val rootedContent = if (darkTheme) rooted_dark_onContainer else rooted_light_onContainer
        val colorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
        val containerColor by animateColorAsState(
            targetValue = if (isRooted) rootedContainer else colors.errorContainer,
            animationSpec = colorSpec,
            label = "statusContainerColor"
        )
        val contentColor by animateColorAsState(
            targetValue = if (isRooted) rootedContent else colors.onErrorContainer,
            animationSpec = colorSpec,
            label = "statusContentColor"
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = containerColor,
            contentColor = contentColor
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ImageLogo()
                Spacer(modifier = Modifier.height(12.dp))
                TextHeader()
                TextHeaderInfo(status)
            }
        }
    }


    //Root Image Logo composable function
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun ImageLogo() {
        Surface(
            modifier = Modifier.size(128.dp),
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Image(
                painter = painterResource(R.drawable.root_act),
                contentDescription = "Image Logo",
                modifier = Modifier.padding(24.dp),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
            )
        }
    }

    //Root Checker app name Text
    @Composable
    fun TextHeader() {
        Text(
            text = "ROOT CHECKER",
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth(),
            style = MaterialTheme.typography.labelLarge
        )
    }

    //Root Info Header text Composable function
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun TextHeaderInfo(mutableVal: String) {
        Text(
            text = mutableVal,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth(),
            style = MaterialTheme.typography.headlineSmallEmphasized
        )
    }

    //Row component composable function for root related info
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun RowComponentInCard(
        strDesc: String,
        mutableVal: String,
        isFirst: Boolean,
        isLast: Boolean
    ) {
        //Outer corners of the group are large, corners between segments are small
        val outerCorner: CornerSize = MaterialTheme.shapes.large.topStart
        val segmentShape = MaterialTheme.shapes.extraSmall
        val topCorner = if (isFirst) outerCorner else segmentShape.topStart
        val bottomCorner = if (isLast) outerCorner else segmentShape.bottomStart

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = segmentShape.copy(
                topStart = topCorner,
                topEnd = topCorner,
                bottomEnd = bottomCorner,
                bottomStart = bottomCorner
            ),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = strDesc,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = mutableVal,
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        //Cancels the current coroutine scope and any running task on destroy
        cancel()
    }


    //Preview for jetpack composable view
    @Preview(showBackground = true)
    @Composable
    fun DefaultPreview() {
        Material3AppTheme {
            MainViewImplementation()
        }
    }
}