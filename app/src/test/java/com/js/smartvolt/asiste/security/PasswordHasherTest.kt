package com.js.smartvolt.asiste.security

import com.js.smartvolt.asiste.model.data.local.sha256
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun hashYVerifyFuncionanConLaClaveCorrecta() {
        val hash = PasswordHasher.hash("ClaveSegura123")

        assertTrue(hash.startsWith("\$2a\$12\$"))
        assertTrue(PasswordHasher.verify("ClaveSegura123", hash))
        assertFalse(PasswordHasher.verify("clave-incorrecta", hash))
        assertFalse(PasswordHasher.necesitaActualizar(hash))
    }

    @Test
    fun elSaltHaceQueDosHashesDeLaMismaClaveSeanDistintos() {
        val primero = PasswordHasher.hash("ClaveSegura123")
        val segundo = PasswordHasher.hash("ClaveSegura123")

        assertNotEquals(primero, segundo)
        assertTrue(PasswordHasher.verify("ClaveSegura123", primero))
        assertTrue(PasswordHasher.verify("ClaveSegura123", segundo))
    }

    @Test
    fun aceptaYDetectaHashesLegadosSha256() {
        val legado = sha256("123456")

        assertTrue(PasswordHasher.verify("123456", legado))
        assertFalse(PasswordHasher.verify("otra-clave", legado))
        assertTrue(PasswordHasher.necesitaActualizar(legado))
    }

    @Test
    fun aceptaYDetectaHashesLegadosPbkdf2() {
        val legado =
            "pbkdf2_sha256:120000:MDEyMzQ1Njc4OWFiY2RlZg:" +
                    "xxC1CRXG2jQTSTMMQapCig7+UJ81gSOaAL9wKIcF4TA"

        assertTrue(PasswordHasher.verify("ClaveSegura123", legado))
        assertFalse(PasswordHasher.verify("otra-clave", legado))
        assertTrue(PasswordHasher.necesitaActualizar(legado))
    }
}
