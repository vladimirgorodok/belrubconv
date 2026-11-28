package com.example.belrubconv.update

import androidx.core.content.FileProvider

/**
 * FileProvider для раздачи APK-файлов при установке обновлений.
 *
 * Обязан быть обычным class с public no-arg конструктором:
 * Android создаёт провайдер рефлексией через AppComponentFactory,
 * а Kotlin `object` имеет приватный конструктор и падает с
 * IllegalAccessException при старте приложения.
 *
 * Пути (paths) передаются через <meta-data> в AndroidManifest.xml,
 * поэтому конструктор не принимает аргументов.
 */
class UpdateFileProvider : FileProvider()
