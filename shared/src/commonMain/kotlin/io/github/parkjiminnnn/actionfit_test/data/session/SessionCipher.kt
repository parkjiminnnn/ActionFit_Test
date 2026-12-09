package io.github.parkjiminnnn.actionfit_test.data.session

/** 세션을 디스크에 남기기 전에 암호화한다. Android는 Keystore 키를 쓰는 구현을 넣는다. */
interface SessionCipher {
    fun encrypt(plain: ByteArray): ByteArray
}
