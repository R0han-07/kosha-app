package com.roshansahu.kosha.core.database

import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * JVM-test implementation of [KeyStoreOps]: an in-memory PKCS12
 * Keystore holding a generated AES-256 key per alias. Same contract,
 * no Android hardware - Robolectric has no AndroidKeyStore provider,
 * and the J-2 instrumented gate exercises the real Keystore on a
 * device.
 */
class TestKeyStoreOps : KeyStoreOps {

    private val keystore: KeyStore = KeyStore.getInstance("PKCS12").apply { load(null, null) }

    companion object {
        // Static like the real Android Keystore: one per JVM/app,
        // shared across provider instances (the app has one provider).
        internal val sharedKeys = mutableMapOf<String, SecretKey>()
    }
    private val keys: MutableMap<String, SecretKey> get() = sharedKeys

    override fun containsAlias(alias: String): Boolean = keys.containsKey(alias)

    override fun deleteAlias(alias: String) {
        keys.remove(alias)
    }

    override fun secretKey(alias: String): SecretKey =
        keys[alias] ?: throw DatabaseKeyLostException()

    override fun generateKey(alias: String): SecretKey {
        keys[alias]?.let { return it }
        val generator = KeyGenerator.getInstance("AES")
        generator.init(256, SecureRandom())
        val key = generator.generateKey()
        keys[alias] = key
        return key
    }
}
