package com.codetalker.di

import com.codetalker.logic.caesar.CaesarCipher
import com.codetalker.logic.morse.MorseCodec
import com.codetalker.logic.replacement.ReplacementCipher
import com.codetalker.security.KeyManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMorseCodec(): MorseCodec = MorseCodec()

    @Provides
    @Singleton
    fun provideCaesarCipher(): CaesarCipher = CaesarCipher()

    @Provides
    @Singleton
    fun provideReplacementCipher(): ReplacementCipher = ReplacementCipher()

    @Provides
    @Singleton
    fun provideKeyManager(): KeyManager = KeyManager()
}
