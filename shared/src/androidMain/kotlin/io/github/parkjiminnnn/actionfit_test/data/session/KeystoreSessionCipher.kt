package io.github.parkjiminnnn.actionfit_test.data.session

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore의 AES 키로 AES-GCM 암호화·복호화한다.
 *
 * 키는 Keystore 안에서만 쓰이고 앱 밖으로 꺼낼 수 없으므로, 암호문이 담긴 DB 파일을 꺼내도 풀 수 없다.
 * 결과는 IV(12바이트) 뒤에 암호문을 붙인 값이다. IV를 매번 새로 만들므로 같은 세션도 저장할 때마다 다른 값이 된다.
 */
class KeystoreSessionCipher : SessionCipher {
    override fun encrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, key()) }
        return cipher.iv + cipher.doFinal(plain)
    }

    override fun decrypt(encrypted: ByteArray): ByteArray {
        val spec = GCMParameterSpec(TAG_BITS, encrypted, 0, IV_SIZE)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.DECRYPT_MODE, key(), spec) }
        return cipher.doFinal(encrypted, IV_SIZE, encrypted.size - IV_SIZE)
    }

    /** 처음 쓸 때 키를 만들고, 이후에는 Keystore에 있는 키를 쓴다. */
    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val spec =
            KeyGenParameterSpec
                .Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply { init(spec) }.generateKey()
    }

    internal companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "session"
        const val TRANSFORMATION = "AES/GCM/NoPadding"

        /** GCM에서 쓰는 IV 길이(바이트). 암호화 결과의 앞부분이다. */
        const val IV_SIZE = 12

        /** GCM 인증 태그 길이(비트). */
        const val TAG_BITS = 128
    }
}
