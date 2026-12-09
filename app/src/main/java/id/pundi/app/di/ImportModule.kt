package id.pundi.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.pundi.app.importer.MlKitReceiptTextRecognizer
import id.pundi.app.importer.PackageShareReceiverSwitch
import id.pundi.app.importer.ReceiptTextRecognizer
import id.pundi.app.importer.ShareReceiverSwitch

@Module
@InstallIn(SingletonComponent::class)
abstract class ImportModule {
    @Binds
    abstract fun bindRecognizer(impl: MlKitReceiptTextRecognizer): ReceiptTextRecognizer

    @Binds
    abstract fun bindShareReceiverSwitch(impl: PackageShareReceiverSwitch): ShareReceiverSwitch
}
