package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object MoshiHelper {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val emailStepListType = Types.newParameterizedType(List::class.java, EmailStep::class.java)
    private val emailStepListAdapter = moshi.adapter<List<EmailStep>>(emailStepListType)

    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

    fun serializeEmailSteps(steps: List<EmailStep>): String {
        return try {
            emailStepListAdapter.toJson(steps)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deserializeEmailSteps(json: String): List<EmailStep> {
        return try {
            if (json.isEmpty()) emptyList() else emailStepListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun serializeBenefits(benefits: List<String>): String {
        return try {
            stringListAdapter.toJson(benefits)
        } catch (e: Exception) {
            "[]"
        }
    }

    fun deserializeBenefits(json: String): List<String> {
        return try {
            if (json.isEmpty()) emptyList() else stringListAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
