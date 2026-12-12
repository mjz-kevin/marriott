package com.marriott.mrt.v10.features.web.cobrand.js_overloads

import android.webkit.JavascriptInterface
import java.lang.reflect.Method

/**
 * Functions and Utils provided by CHASE so that we can take care of some JS functions that
 * manage pdfs and post back errors, etc.
 */
object JSWebBridge {
    // This is just any value other than actual JS Bridge handler.
    const val APP_JS_BRIDGE = "JPKJSBridgeHandler"

    // This is the actual JS Bridge Handler
    const val JS_VAR_NAME_FOR_BRIDGE = "JPKJavaScriptBridgeHandler"

    private val registeredMethods = mutableMapOf<String, String>()

    fun generateApiFromRegisteredMethods(): String {
        val createArguments = "createArguments : function(params) {" +
                "var args;" +
                "if (params !== undefined && params !== null) {" +
                "args = Object.keys(params).map(function(key){" +
                "return encodeURIComponent(key) + '=' + encodeURIComponent(params[key]);" +
                "}).join('&');" +
                "}" +
                "return args;" +
                "}"
        val stringBuilder = StringBuilder()
        stringBuilder.append("var $JS_VAR_NAME_FOR_BRIDGE = {")
        stringBuilder.append(createArguments)
        for ((jsFunctName, nativeMethodName) in registeredMethods) {
            stringBuilder.append(",")
            stringBuilder.append(buildJavaScriptMethod(jsFunctName, nativeMethodName))
        }
        stringBuilder.append("};")
        return stringBuilder.toString()
    }

    private fun buildJavaScriptMethod(jsFunctionName: String, nativeMethodName: String): String? {
        return String.format(
                "%s : function(params) {%s.%s(this.createArguments(params));}",
                jsFunctionName,
                APP_JS_BRIDGE,
                nativeMethodName
        )
    }

    fun registerFunctionWithNativeMethod(jsFunction: String, nativeMethod: String) {
        registeredMethods[jsFunction] = nativeMethod
    }

    /**
     * Utility to build a [JSWebViewBridge] using annotations from a given object that implements
     * Javascript interface.
     *
     * @param jsInterfaceObj object implementing JS interface methods annotated with
     * [JavascriptInterface] and [JSWebBridgeMapping]
     * @return [JSWebViewBridge] object with mappings for JS and native methods implemented by the given jsInterfaceObj
     */
    fun buildJSBridge(jsInterfaceObj: Any?) {
        if (jsInterfaceObj == null) return
        for (m in getJsInterfaceMethods(jsInterfaceObj.javaClass)) {
            val annotation: JSWebBridgeMapping = m.getAnnotation(JSWebBridgeMapping::class.java)
            var jsMethodName = annotation.value
            if (jsMethodName.isEmpty()) jsMethodName = m.name
            registerFunctionWithNativeMethod(jsMethodName, m.name)
        }
    }

    //get methods annotated with @JavascriptInterface
    private fun getJsInterfaceMethods(jsInterfaceClass: Class<*>): Array<Method> {
        val methods: MutableList<Method> = ArrayList()
        for (m in jsInterfaceClass.methods) {
            if (m.isAnnotationPresent(JavascriptInterface::class.java)) methods.add(m)
        }
        return methods.toTypedArray()
    }
}
