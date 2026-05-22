package com.codetalker.di

import com.codetalker.ai.OfflineTranslator
import com.codetalker.ai.Translator
import com.codetalker.logic.caesar.CaesarCipher
import com.codetalker.logic.character.BrailleCodec
import com.codetalker.logic.character.NatoCodec
import com.codetalker.logic.morse.MorseCodec
import com.codetalker.logic.replacement.ReplacementCipher
import com.codetalker.security.KeyManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindTranslator(impl: OfflineTranslator): Translator

    companion object {
        @Provides @Singleton fun provideMorseCodec()       = MorseCodec()
        @Provides @Singleton fun provideCaesarCipher()     = CaesarCipher()
        @Provides @Singleton fun provideReplacementCipher()= ReplacementCipher()
        @Provides @Singleton fun provideBrailleCodec()     = BrailleCodec()
        @Provides @Singleton fun provideNatoCodec()        = NatoCodec()
        @Provides @Singleton fun provideKeyManager()       = KeyManager()
    }
}
