import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.google.devtools.ksp)
	alias(libs.plugins.secrets)
	alias(libs.plugins.google.services)
}

android {
	namespace = "com.zorvex.network"
	compileSdk { version = release(37) { minorApiLevel = 0 } }

	defaultConfig {
		applicationId = "com.zorvex.network"
		minSdk = 24
		targetSdk = 37
		versionCode = 1
		versionName = "1.0.0"

		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
	}

	// Do not remove or modify these signingConfigs. They are necessary for building, installing,
	// and updating Android apps in AI Studio.
	    signingConfigs {
        create("release") {
            val keystorePath = "${rootDir}/darknexus-release.keystore"
            storeFile = file(keystorePath)
            storePassword = "darknexus"
            keyAlias = "darknexus"
            keyPassword = "darknexus"
        }

        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
	buildTypes {
		release {
			isCrunchPngs = false
			isMinifyEnabled = false
			proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
			// Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
			// AI Studio.
			signingConfig = signingConfigs.getByName("release")
		}
		debug {
			// Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
			// AI Studio.
			signingConfig = signingConfigs.getByName("debugConfig")
		}
	}
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_11
		targetCompatibility = JavaVersion.VERSION_11
	}
	buildFeatures {
		compose = false
		viewBinding = true
		buildConfig = true
	}
	testOptions { unitTests { isIncludeAndroidResources = true } }
	dependenciesInfo {
		includeInApk = false
		includeInBundle = true
	}
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
	propertiesFileName = ".env"
	defaultPropertiesFileName = ".env.example"
	ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
	implementation(libs.androidx.appcompat)
	implementation(libs.material)
	implementation(libs.androidx.constraintlayout)
	implementation(libs.androidx.recyclerview)
	implementation(libs.androidx.fragment)
	implementation(libs.androidx.cardview)
	implementation(libs.androidx.swiperefreshlayout)
	implementation(libs.androidx.lifecycle.livedata)
	implementation(libs.androidx.lifecycle.viewmodel)
	implementation(libs.androidx.core.ktx)
	implementation(libs.androidx.lifecycle.runtime.ktx)
	implementation(libs.androidx.room.runtime)
	annotationProcessor(libs.androidx.room.compiler)

	// Unused template dependencies kept commented for smaller APK and faster builds:
	// implementation(platform(libs.androidx.compose.bom))
	// implementation(platform(libs.firebase.bom))
	// implementation(libs.androidx.activity.compose)
	// implementation(libs.androidx.compose.material.icons.core)
	// implementation(libs.androidx.compose.material.icons.extended)
	// implementation(libs.androidx.compose.material3)
	// implementation(libs.androidx.compose.ui)
	// implementation(libs.androidx.compose.ui.graphics)
	// implementation(libs.androidx.compose.ui.tooling.preview)
	// implementation(libs.androidx.lifecycle.runtime.compose)
	// implementation(libs.androidx.lifecycle.viewmodel.compose)
	// implementation(libs.androidx.room.ktx)
	// implementation(libs.converter.moshi)
	// implementation(libs.firebase.ai)
	// implementation(libs.firebase.appcheck.recaptcha)
	// implementation(libs.firebase.appcheck.debug)
	// implementation(libs.kotlinx.coroutines.android)
	// implementation(libs.kotlinx.coroutines.core)
	// implementation(libs.logging.interceptor)
	// implementation(libs.moshi.kotlin)
	// implementation(libs.okhttp)
	// implementation(libs.retrofit)

	testImplementation(libs.androidx.core)
	testImplementation(libs.androidx.junit)
	testImplementation(libs.junit)
	testImplementation(libs.robolectric)
	androidTestImplementation(libs.androidx.espresso.core)
	androidTestImplementation(libs.androidx.junit)
	androidTestImplementation(libs.androidx.runner)
}
