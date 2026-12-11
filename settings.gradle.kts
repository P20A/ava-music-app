pluginManagement {
    repositories {
        maven { url = uri("https://maven.myket.ir/") }
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://maven.myket.ir")
        maven("https://jitpack.io")
    }
}

rootProject.name = "AvaMusic"

include(":app")
include(":core:common")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:navigation")
include(":core:security")
include(":feature:authentication")
include(":feature:home")
include(":feature:music")
include(":feature:artists")
include(":feature:albums")
include(":feature:categories")
include(":feature:playlists")
include(":feature:profile")
include(":feature:settings")
include(":feature:search")
include(":feature:submissions")
include(":domain:model")
include(":domain:repository")
include(":domain:usecase")
include(":data:remote")
include(":data:local")
include(":data:repository")
include(":di")