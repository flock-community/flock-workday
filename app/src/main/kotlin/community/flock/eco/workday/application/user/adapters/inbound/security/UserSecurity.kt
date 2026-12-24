package community.flock.eco.workday.application.user.adapters.inbound.security

import community.flock.eco.workday.application.common.domain.model.ApiLogin
import community.flock.eco.workday.application.common.domain.model.ApiLoginMethod
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import community.flock.eco.workday.application.user.domain.model.UserWithAccount
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser

// The principals of a logged-in user. The name of each is the code of the user.

class UserSecurityOauth2(
    val user: User,
    val account: UserAccountOauth,
    token: OidcIdToken,
) : DefaultOidcUser(user.getGrantedAuthority(), token) {
    constructor(userAccount: UserWithAccount<UserAccountOauth>, token: OidcIdToken) : this(userAccount.user, userAccount.account, token)

    override fun getName(): String = user.code
}

class UserSecurityPassword(
    val user: User,
    val account: UserAccountPassword,
) : UserDetails {
    constructor(userAccount: UserWithAccount<UserAccountPassword>) : this(userAccount.user, userAccount.account)

    override fun getAuthorities() = user.getGrantedAuthority()

    override fun isEnabled() = user.enabled

    override fun getUsername() = user.code

    override fun getPassword() = account.secret

    override fun isCredentialsNonExpired() = true

    override fun isAccountNonExpired() = true

    override fun isAccountNonLocked() = true
}

class UserSecurityKey(
    val user: User,
    val account: UserAccountKey,
) : UserDetails,
    ApiLogin {
    constructor(userAccount: UserWithAccount<UserAccountKey>) : this(userAccount.user, userAccount.account)

    override val method get() = ApiLoginMethod.API_KEY

    override val clientId get() = null

    override fun getAuthorities() = user.getGrantedAuthority()

    override fun isEnabled() = user.enabled

    override fun getUsername() = user.code

    override fun getPassword() = null

    override fun isCredentialsNonExpired() = true

    override fun isAccountNonExpired() = true

    override fun isAccountNonLocked() = true
}

private fun User.getGrantedAuthority(): List<GrantedAuthority> =
    this.authorities
        .map { SimpleGrantedAuthority(it) }
        .toList()
