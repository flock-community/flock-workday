package community.flock.eco.workday.application.config

import community.flock.eco.workday.application.common.domain.model.ApiLogin
import community.flock.eco.workday.application.common.domain.model.ApiLoginMethod
import community.flock.eco.workday.application.user.domain.model.User
import org.springframework.context.annotation.Conditional
import org.springframework.core.convert.converter.Converter
import org.springframework.security.authentication.AbstractAuthenticationToken
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException
import org.springframework.stereotype.Component

// Principal name must be user.code so downstream findByUserCode(authentication.name) works
// like every other auth path. Signature/iss/exp are already validated by the JwtDecoder.
@Component
@Conditional(HydraIssuerConfigured::class)
class HydraJwtAuthenticationConverter(
    private val userResolver: KratosIdentityUserResolver,
) : Converter<Jwt, AbstractAuthenticationToken> {
    override fun convert(jwt: Jwt): AbstractAuthenticationToken {
        val sub =
            jwt.subject
                ?: throw InvalidBearerTokenException("JWT had no sub claim")
        val user: User = userResolver.resolve(sub, jwt.tokenValue)
        return AccessTokenAuthentication(
            userCode = user.code,
            authorities = user.authorities.map { SimpleGrantedAuthority(it) },
            clientId = jwt.getClaimAsString("client_id"),
        )
    }
}

/** The login of a user with an access token of flock-auth, which [clientId] asked for. */
class AccessTokenAuthentication(
    userCode: String,
    authorities: Collection<GrantedAuthority>,
    override val clientId: String?,
) : UsernamePasswordAuthenticationToken(userCode, null, authorities),
    ApiLogin {
    override val method get() = ApiLoginMethod.ACCESS_TOKEN
}
