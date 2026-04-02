package com.example.myapplication.data.network

import com.example.myapplication.data.model.ApiResponse
import com.squareup.moshi.*
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

class ApiResponseAdapter<T>(private val elementAdapter: JsonAdapter<T>) : JsonAdapter<ApiResponse<T>>() {
    @FromJson
    override fun fromJson(reader: JsonReader): ApiResponse<T>? {
        var code = 0
        var count: Int? = null
        val items = mutableListOf<T>()

        reader.beginObject()
        while (reader.hasNext()) {
            when (val name = reader.nextName()) {
                "code" -> code = reader.nextInt()
                "count" -> count = reader.nextInt()
                else -> {
                    // Check if name is a number (e.g., "0", "1", "2")
                    if (name.all { it.isDigit() }) {
                        try {
                            elementAdapter.fromJson(reader)?.let { items.add(it) }
                        } catch (e: Exception) {
                            reader.skipValue()
                        }
                    } else {
                        reader.skipValue()
                    }
                }
            }
        }
        reader.endObject()
        return ApiResponse(code, count, items)
    }

    @ToJson
    override fun toJson(writer: JsonWriter, value: ApiResponse<T>?) {
        throw UnsupportedOperationException("Serialization of ApiResponse is not implemented")
    }
}

class ApiResponseAdapterFactory : JsonAdapter.Factory {
    override fun create(type: Type, annotations: Set<Annotation>, moshi: Moshi): JsonAdapter<*>? {
        if (getRawType(type) != ApiResponse::class.java) {
            return null
        }
        val elementType = (type as ParameterizedType).actualTypeArguments[0]
        val elementAdapter = moshi.adapter<Any>(elementType)
        return ApiResponseAdapter(elementAdapter)
    }

    private fun getRawType(type: Type): Class<*> {
        return when (type) {
            is Class<*> -> type
            is ParameterizedType -> type.rawType as Class<*>
            else -> throw IllegalArgumentException("Expected a Class or ParameterizedType, but was $type")
        }
    }
}
