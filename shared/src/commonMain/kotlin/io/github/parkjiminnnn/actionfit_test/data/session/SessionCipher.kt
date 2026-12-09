package io.github.parkjiminnnn.actionfit_test.data.session

/** 세션을 디스크에 남기기 전에 암호화하고, 다시 읽을 때 복호화한다. Android는 Keystore 키를 쓰는 구현을 넣는다. */
interface SessionCipher {
    fun encrypt(plain: ByteArray): ByteArray

    /** [encrypt]의 결과를 원래 값으로 되돌린다. 키가 없어졌거나 값이 손상됐으면 예외를 던진다. */
    fun decrypt(encrypted: ByteArray): ByteArray
}
