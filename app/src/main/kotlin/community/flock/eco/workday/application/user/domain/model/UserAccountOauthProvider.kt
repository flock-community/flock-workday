package community.flock.eco.workday.application.user.domain.model

enum class UserAccountOauthProvider(
    name: String,
) {
    GOOGLE("google"),
    FACEBOOK("facebook"),
    GITHUB("github"),
    KRATOS("kratos"),
}
