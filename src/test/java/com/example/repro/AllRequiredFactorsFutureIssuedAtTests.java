package com.example.repro;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authorization.AllRequiredFactorsAuthorizationManager;
import org.springframework.security.authorization.FactorAuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.FactorGrantedAuthority;

import static org.assertj.core.api.Assertions.assertThat;

class AllRequiredFactorsFutureIssuedAtTests {

	@Test
	void authorizeWhenFutureIssuedAtThenDenied() {
		Instant now = Instant.parse("2026-12-05T00:00:00Z");
		Instant futureIssuedAt = now.plus(Duration.ofHours(24));

		AllRequiredFactorsAuthorizationManager<Object> manager = AllRequiredFactorsAuthorizationManager.builder()
			.requireFactor((factor) -> factor.passwordAuthority().validDuration(Duration.ofMinutes(5)))
			.build();
		manager.setClock(Clock.fixed(now, ZoneOffset.UTC));

		FactorGrantedAuthority futureFactor = FactorGrantedAuthority
			.withAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY)
			.issuedAt(futureIssuedAt)
			.build();
		Authentication authentication = new TestingAuthenticationToken("user", "password", futureFactor);

		FactorAuthorizationDecision decision = manager.authorize(() -> authentication, new Object());

		// Fails: decision.isGranted() returns true because now.isBefore(issuedAt.plus(validDuration))
		// does not check whether issuedAt is in the future.
		assertThat(decision.isGranted()).isFalse();
	}

	@Test
	void authorizeWhenExpiredThenDenied() {
		Instant now = Instant.parse("2026-12-05T00:00:00Z");
		Instant expiredIssuedAt = now.minus(Duration.ofMinutes(10));

		AllRequiredFactorsAuthorizationManager<Object> manager = AllRequiredFactorsAuthorizationManager.builder()
			.requireFactor((factor) -> factor.passwordAuthority().validDuration(Duration.ofMinutes(5)))
			.build();
		manager.setClock(Clock.fixed(now, ZoneOffset.UTC));

		FactorGrantedAuthority expiredFactor = FactorGrantedAuthority
			.withAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY)
			.issuedAt(expiredIssuedAt)
			.build();
		Authentication authentication = new TestingAuthenticationToken("user", "password", expiredFactor);

		FactorAuthorizationDecision decision = manager.authorize(() -> authentication, new Object());

		assertThat(decision.isGranted()).isFalse();
	}

}
