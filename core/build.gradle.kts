plugins {
    id("datetime-polyglot.common")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines)
            implementation(libs.kotlinx.datetime)
        }
        webMain.dependencies {
            implementation(kotlinWrappers.js)
        }
        webTest.dependencies {
            npm("@js-joda/timezone", "3.2.1")
        }
    }
}
