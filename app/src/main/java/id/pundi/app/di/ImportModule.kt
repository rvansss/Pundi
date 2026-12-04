package id.pundi.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.pundi.app.importer.MlKitReceiptTextRecognizer
import id.pundi.app.importer.ReceiptTextRecognizer

@Module
@InstallIn(SingletonComponent::class)
abstract class ImportModule {
    @Binds
    abstract fun bindRecognizer(impl: MlKitReceiptTextRecognizer): ReceiptTextRecognizer
}
