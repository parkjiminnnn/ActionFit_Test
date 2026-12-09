package io.github.parkjiminnnn.actionfit_test.data.session

import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/** Android Keystore는 기기(에뮬레이터)에서만 동작하므로 기기 테스트로 확인한다. */
class KeystoreSessionCipherDeviceTest {
    private val cipher = KeystoreSessionCipher()
    private val plain = "token-1".encodeToByteArray()

    @Test
    fun 같은_값도_암호화할_때마다_결과가_다르다() {
        assertFalse(cipher.encrypt(plain).contentEquals(cipher.encrypt(plain)))
    }

    @Test
    fun Keystore의_키로_풀면_원래_값이_나온다() {
        val encrypted = cipher.encrypt(plain)

        val key =
            KeyStore
                .getInstance(KeystoreSessionCipher.KEYSTORE)
                .apply { load(null) }
                .getKey(KeystoreSessionCipher.KEY_ALIAS, null) as SecretKey
        val decrypted =
            Cipher
                .getInstance(KeystoreSessionCipher.TRANSFORMATION)
                .apply { init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, encrypted, 0, 12)) }
                .doFinal(encrypted, 12, encrypted.size - 12)

        assertContentEquals(plain, decrypted)
    }

    @Test
    fun 암호화한_값을_복호화하면_원래_값이_나온다() {
        assertContentEquals(plain, cipher.decrypt(cipher.encrypt(plain)))
    }

    @Test
    fun 손상된_값은_복호화하지_못한다() {
        val tampered = cipher.encrypt(plain).also { it[it.lastIndex] = (it.last() + 1).toByte() }

        assertFailsWith<Exception> { cipher.decrypt(tampered) }
    }
}
