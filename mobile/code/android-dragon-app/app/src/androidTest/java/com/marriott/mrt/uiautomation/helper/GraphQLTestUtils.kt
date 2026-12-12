package com.marriott.mrt.uiautomation.helper

import android.content.Context
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.delete
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object GraphQLWireMockUtils {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    fun stubGetRequest(
            path: String, statusCode: Int, responseJson: String? = null,
            responseAssetFile: String? = null, contentType: String = "application/json"
    ) {
        val json = when {
            responseJson != null -> responseJson
            responseAssetFile != null -> loadJsonFromAsset(responseAssetFile)
            else -> throw IllegalArgumentException(
                    "Either responseJson or responseAssetFile must be provided."
            )
        }

        BaseTest.wireMockServer.stubFor(
                get(urlEqualTo(path)).willReturn(
                        aResponse().withStatus(statusCode)
                                .withHeader("Content-Type", contentType).withBody(json)
                )
        )
    }

    fun stubGetRequestRegex(
            regexPath: String, responseAssetFile: String, statusCode: Int,
            contentType: String = "application/json"
    ) {
        val json = loadJsonFromAsset(responseAssetFile)
        BaseTest.wireMockServer.stubFor(
                get(urlPathMatching(regexPath)).withQueryParam("version", equalTo("3.1"))
                        .willReturn(
                                aResponse().withStatus(statusCode)
                                        .withHeader("Content-Type", contentType).withBody(json)
                        )
        )
    }

    fun stubPostRequestRegex(
            regexPath: String, responseAssetFile: String, statusCode: Int,
            contentType: String = "application/json"
    ) {
        val json = loadJsonFromAsset(responseAssetFile)
        BaseTest.wireMockServer.stubFor(
                post(urlPathMatching(regexPath)).withQueryParam("version", equalTo("3.1"))
                        .willReturn(
                                aResponse().withStatus(statusCode)
                                        .withHeader("Content-Type", contentType).withBody(json)
                        )
        )
    }


    // Stub a GraphQL request with a raw response (useful for errors, Reads stubbed json)
    fun stubRawGraphQLResponseFromFile(
            responseAssetFile: String, graphQLPath: String, statusCode: Int = 200
    ) {
        val json = loadJsonFromAsset(responseAssetFile)

        BaseTest.wireMockServer.stubFor(
                post(urlEqualTo(graphQLPath)).willReturn(
                        aResponse().withStatus(statusCode)
                                .withHeader("Content-Type", "application/json")
                                .withBody(json)
                )
        )
    }

    fun stubDeleteRawGraphQLResponseFromFile(
            responseAssetFile: String, graphQLPath: String, statusCode: Int = 200
    ) {
        val json = loadJsonFromAsset(responseAssetFile)

        BaseTest.wireMockServer.stubFor(
                delete(urlEqualTo(graphQLPath)).willReturn(
                        aResponse().withStatus(statusCode)
                                .withHeader("Content-Type", "application/json")
                                .withBody(json)
                )
        )
    }

    // Loads a JSON string from assets (located in src/androidTest/assets/graphql)
    fun loadJsonFromAsset(fileName: String): String {
        val context = InstrumentationRegistry.getInstrumentation().context
        val assetManager = context.assets
        val fullPath = "graphql/$fileName"
        Log.d("ASSET_DEBUG", "Trying to load: $fullPath")
        return assetManager.open(fullPath).bufferedReader().use { it.readText() }
    }

    fun updateJsonFieldAndWriteToFile(
            context: Context,
            assetFileName: String,
            keyPath: List<Any>,
            newValue: Any,
            outputFileName: String
    ): File {
        val originalJson = JSONObject(readAssetFile(context, assetFileName))
        val updatedJson = updateJsonValue(originalJson, keyPath, newValue) as JSONObject
        return writeJsonToTempFile(context, updatedJson, outputFileName)
    }

    private fun readAssetFile(context: Context, fileName: String): String {
        return context.assets.open(fileName).bufferedReader().use { it.readText() }
    }

    private fun writeJsonToTempFile(context: Context, json: JSONObject, fileName: String): File {
        val outputDir = context.cacheDir // or context.filesDir
        val outputFile = File(outputDir, fileName)
        outputFile.writeText(json.toString(2)) // pretty print with indent
        return outputFile
    }

    private fun updateJsonValue(json: Any, keyPath: List<Any>, newValue: Any): Any {
        if (keyPath.isEmpty()) return json

        when (json) {
            is JSONObject -> {
                val key = keyPath[0] as? String
                        ?: throw IllegalArgumentException("Expected String key for JSONObject, got: ${keyPath[0]}")
                if (keyPath.size == 1) {
                    json.put(key, newValue)
                } else {
                    val next = json.opt(key) ?: JSONObject()
                    val updated = updateJsonValue(next, keyPath.drop(1), newValue)
                    json.put(key, updated)
                }
                return json
            }

            is JSONArray -> {
                val index = keyPath[0] as? Int
                        ?: throw IllegalArgumentException("Expected Int index for JSONArray, got: ${keyPath[0]}")
                if (index >= json.length()) throw IndexOutOfBoundsException("Index $index out of bounds for JSONArray")
                if (keyPath.size == 1) {
                    json.put(index, newValue)
                } else {
                    val next = json.get(index)
                    val updated = updateJsonValue(next, keyPath.drop(1), newValue)
                    json.put(index, updated)
                }
                return json
            }

            else -> throw IllegalArgumentException("Unsupported JSON element at path: $json")
        }
    }
}