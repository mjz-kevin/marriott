package com.marriott.mrt.v10.core.config

import com.marriott.mrt.BuildConfig
import com.marriott.mrt.v10.core.config.EndpointConstants.GQL.GQL_PATH

/**
 * This class is to define Enpoints for new application.
 */

object EndpointConstants {

    /**
     * Accertify URLs and Account GUID
     */
    object Accertify {

        const val ACCERTIFY_URL_DEV = "https://risk-staging-api.inauth.com/v2/mobile/message"
        const val ACCERTIFY_ACCOUNT_GUID_DEV = BuildConfig.ACCERTIFY_ACCOUNT_GUID_DEV
        const val ACCERTIFY_APPID_DEV = BuildConfig.ACCERTIFY_APPID_DEV

        const val ACCERTIFY_URL_PROD = "https://risk-api.inauth.com/v2/mobile/message"
        const val ACCERTIFY_ACCOUNT_GUID_PROD = BuildConfig.ACCERTIFY_ACCOUNT_GUID_PROD
        const val ACCERTIFY_APPID_PROD = BuildConfig.ACCERTIFY_APPID_PROD
    }

    /**
     * GraphQL endpoints.
     */
    object GQL {
        const val GQL_PATH = "/v1/graph/query"
        const val GQL_CI: String = "ci"
        const val GQL_CI_EXPERIMENTAL: String = "ci-experimental"
        const val GQL_EXPERIMENTAL: String = "experimental"
        const val GQL_CI_PATH = "/v1/graph/$GQL_CI/query"
        const val GQL_CI_EXPERIMENTAL_PATH = "/v1/graph/$GQL_CI_EXPERIMENTAL/query"
        const val GQL_EXPERIMENTAL_PATH = "/v1/graph/$GQL_EXPERIMENTAL/query"
        const val DEV = "https://gatewaydsapdev1.marriott.com$GQL_PATH"
        const val DEV2 = "https://gatewaydsapdev2.marriott.com$GQL_PATH"
        const val TST = "https://gatewaydsaptst1.marriott.com$GQL_PATH"
        const val TST2 = "https://gatewaydsaptst2.marriott.com$GQL_PATH"
        const val UAT = "https://gatewaydsapuat1.marriott.com$GQL_PATH"
        const val UAT2 = "https://gatewaydsapuat2.marriott.com$GQL_PATH"
        const val STG = "https://interceptor-stg.csh.marriott.com.cn$GQL_PATH"
        const val PERF = "https://interceptor-perf.marriott.com.cn$GQL_PATH"
        const val PERF2 = "https://gatewaydsapprf2.marriott.com$GQL_PATH"
        const val PROD = "https://interceptor-prod.marriott.com.cn$GQL_PATH"
        const val WRM = "http://localhost:8080$GQL_PATH"

    }

    /**
     * Marriott EAPIs endpoints.
     */
    object EAPI {
        const val DEV_1 = "https://gatewaydsapdev1.marriott.com"
        const val DEV_2 = "https://gatewaydsapdev2.marriott.com"
        const val TST_1 = "https://gatewaydsaptst1.marriott.com"
        const val TST_2 = "https://gatewaydsaptst2.marriott.com"
        const val UAT_1 = "https://gatewaydsapuat1.marriott.com"
        const val UAT_2 = "https://gatewaydsapuat2.marriott.com"
        const val STG = "https://interceptor-stg.csh.marriott.com.cn"
        const val PERF = "https://interceptor-perf.marriott.com.cn"
        const val PERF2 = "https://gatewaydsapprf2.marriott.com"
        const val PROD = "https://interceptor-prod.marriott.com.cn"
        const val WRM = "http://localhost:8080"
    }

    /**
     * Marriott EAPIs endpoints.
     */
    object AkamaiConfig {
        const val DEV_1 = "https://gatewaydsapdev1.marriott.com"
        const val DEV_2 = "https://gatewaydsapdev2.marriott.com"
        const val TST_1 = "https://gatewaydsaptst1.marriott.com"
        const val TST_2 = "https://gatewaydsaptst2.marriott.com"
        const val UAT_1 = "https://gatewaydsapuat1.marriott.com"
        const val UAT_2 = "https://gatewaydsapuat2.marriott.com"
        const val STG = "https://gatewaydsapstg1.marriott.com"
        const val PERF = "https://gatewaydsapprf1.marriott.com"
        const val PERF2 = "https://gatewaydsapprf2.marriott.com"
        const val PROD = "https://gatewaydsapprd.marriott.com"
        const val WRM = "http://localhost:8080"
    }

    /**
     * Great Landing : First Copy Endpoints
     */
    object FirstCopy {
        const val PROD = "https://mobile.marriott.com.cn"
        const val DEV = "https://qamobile.marriott.com.cn"
        const val WRM = "http://localhost:8080"

    }

    /**
     * Artifactory endpoints
     */
    object Config {
        const val DEV = "https://gatewaydsapprf1.marriott.com/mobile-dev/"
        const val PERF = "https://gatewaydsapprf1.marriott.com/mobile-staging/"
        const val PROD = "https://gatewaydsapprd.marriott.com/mobile/"
        const val WRM = "http://localhost:8080"

    }

    object KillSwitch {
        const val DEV = "https://gatewaydsapprf1.marriott.com/mobile-dev/mobfile.json"
        const val PROD = "https://www.marriott.com/mobfile.json"
    }

    /**
     * Endpoints for MPG
     */
    object MPG {
        const val QA_1 = "https://pspqa1.marriott.com/marriott/services2/mpg/"
        const val QA_4 = "https://pspqa4.marriott.com/marriott/services2/mpg/"
        const val PERF = "https://pspperfa.marriott.com/marriott/services2/mpg/"
        const val PROD = "https://psp.marriott.com/marriott/services2/mpg/"
        const val BASIC_ALL_ENV = BuildConfig.MPG_BASIC_ALL_ENV
        const val BASIC_DEV = BuildConfig.MPG_BASIC_DEV
        const val BASIC_PROD = BuildConfig.MPG_BASIC_PROD
    }

    /**
     * Salesforce URLS; Community ids
     */
    object Salesforce {
        const val DEV = "https://marriottintl--cfrstdev.cs20.my.salesforce.com"
        const val TST_1 = "https://marriottintl--dttqa.sandbox.my.salesforce.com"
        const val TST_2 = "https://marriottintl--dttqa.sandbox.my.salesforce.com"
        const val STAGE = "https://marriottintl--dttuat.sandbox.my.salesforce.com"
        const val PREPROD = "https://marriottintl--empowerqa.sandbox.my.salesforce.com"
        const val PROD = "https://marriottintl.my.salesforce.com"
    }

    object Allianz {
        const val DEV = "https://uat.etravelprotection.com/es-api/"
        const val PROD = "https://www.etravelprotection.com/es-api/"
    }

    /**
     * Mobile Key Framework Endpoints
     */
    object MobileKey {
        const val ONITY_DEV = "dkintekey.keytest.net"
        const val ONITY_PROD = "key.directkey.net"

        // Saflok/Legic Constants
        const val SAFLOK_URL_DEV = "https://integration.legicconnect.com/public"
        const val SAFLOK_URL_PROD = "https://api.legicconnect.com/public"
        const val SAFLOK_KEY_DEV = BuildConfig.SAFLOK_KEY_DEV
        const val SAFLOK_KEY_PROD = BuildConfig.SAFLOK_KEY_PROD
        const val SAFLOK_MOBILE_APP_ID: Long = 10007
        const val SAFLOK_USER_NAME = "WalletMarriottTechUser"
    }

    /**
     * Marriott Certificate pinning
     */
    object MarriottCertificatePinning {
        val TST = arrayOf<String>(
                /*
                CERTIFICATE PINNING DISABLED IN 10.51.0 TO RESOLVE APPDOME ISSUE

                BuildConfig.MarriottCertificatePinning_TST_1, // Leaf pin
                // Leaf pin
                BuildConfig.MarriottCertificatePinning_TST_2, // Leaf pin
                //Middle Certificate : CN=qamobile.marriott.com.cn; First copy pins valid till 2030
                //This pin will be used by DSAP url's in future
                BuildConfig.MarriottCertificatePinning_TST_3
                 */
        )
        val PROD = arrayOf<String>(
                /*
                CERTIFICATE PINNING DISABLED IN 10.51.0 TO RESOLVE APPDOME ISSUE

                //LEAF Certificate : CN=gatewaydsapprd.marriott.com ; validity : October 29,2019 - Nov 28,2021
                BuildConfig.MarriottCertificatePinning_Prod_1,
                //LEAF Certificate : CN=gatewaydsapprd.marriott.com ; validity : August 24, 2021  - September 23, 2022
                BuildConfig.MarriottCertificatePinning_Prod_2,
                //Middle Certificate : CN=mobile.marriott.com.cn; First copy pins valid till 2030
                //This pin will be used by DSAP url's in future
                BuildConfig.MarriottCertificatePinning_Prod_3
                 */
        )
        val TST2 = arrayOf<String>()
        val DEV1 = arrayOf<String>()
        val DEV2 = arrayOf<String>()
        val UAT1 = arrayOf<String>()
        val UAT2 = arrayOf<String>()
        val STG = arrayOf<String>()
        val PERF = arrayOf<String>()
        val PERF2 = arrayOf<String>()
    }

    /**
     *
     * Client Secrets
     */
    object ClientSecret {
        const val TEST = BuildConfig.ClientSecret_Test_2023_08
        const val PROD = BuildConfig.ClientSecret_Prod_2023_08
        const val PERF = BuildConfig.ClientSecret_Perf_2023_08
        const val PERF2 = BuildConfig.ClientSecret_Perf_2023_08
    }

    object CNClientId {
        const val TEST = BuildConfig.CN_CLIENT_ID_TEST
        const val PROD = BuildConfig.CN_CLIENT_ID_PROD
    }

    object BrightCove {
        const val BRIGHT_COVE_ENDPOINT = "https://edge.api.brightcove.com/"
        const val BRIGHT_COVE_ACCOUNT_ID = BuildConfig.BRIGHT_COVE_ACCOUNT_ID
        const val BRIGHT_COVE_POLICY_TOKEN = BuildConfig.BRIGHT_COVE_POLICY_TOKEN
    }

    object Hvmb {
        const val HVMB_NON_PROD_DOMAIN = "qa1.hvmi.marriott.com"
        const val HVMB_PROD_DOMAIN = "homes-and-villas.marriott.com"
        const val HVMB_DEFAULT_URL = "https://homes-and-villas.marriott.com/"
        const val HVMB_DEFAULT_LLE_URL = "https://qa1.hvmi.marriott.com/"
    }

    object Sonder {
        const val SONDER_PROD_DOMAIN = "sonder.com"
        const val SONDER_NON_PROD_DOMAIN = "sonder-preview.com"
        const val SONDER_DEFAULT_URL = "https://sonder.com/"
        const val SONDER_DEFAULT_LLE_URL = "https://sonder-preview.com/"
        const val SONDER_REDIRECT_LLE_URL =
                "https://ffa-oidc-ffa-oidc-staging-3.sonder-preview.com/par/token/"
        const val SONDER_REDIRECT_PROD_URL = "https://seamless.auth.sonder.com/"
    }

    object Mcom {
        const val PROD = "https://www.marriott.com"
        const val LLE = "https://www.swi-bpv.marriott.com"
        const val MCOM_PROD_DOMAIN = "marriott.com"
        const val MCOM_NON_PROD_DOMAIN = "swi-bpv.marriott.com"
    }

    object QrvCorporate {
        const val PROD = "https://businesstravel.marriott.com"
        const val LLE = "https://test.businesstravel.marriott.com"
        const val QRV_CORPORATE_PROD_DOMAIN = "businesstravel.marriott.com"
        const val QRV_CORPORATE_NON_PROD_DOMAIN = "test.businesstravel.marriott.com"
    }

    object Mididi {
        const val DEV = "https://travelpartner-api-dev.marriott.com.cn"
        const val TEST = "https://travelpartner-api-test.marriott.com.cn"
        const val STG = "https://travelpartner-api-stg.marriott.com.cn"
        const val PERF = "https://travelpartner-api-perf.marriott.com.cn"
        const val PROD = "https://travelpartner-api.marriott.com.cn"

        const val MIDIDI_FE_DEV_DOMAIN = "travelpartner-dev.marriott.com.cn"
        const val MIDIDI_FE_TEST_DOMAIN = "travelpartner-test.marriott.com.cn"
        const val MIDIDI_FE_STG_DOMAIN = "travelpartner-stg.marriott.com.cn"
        const val MIDIDI_FE_PERF_DOMAIN = "travelpartner-perf.marriott.com.cn"
        const val MIDIDI_FE_PROD_DOMAIN = "travelpartner.marriott.com.cn"

        const val MIDIDI_AUTH_ERROR_PATH = "/didi/auth-error"
    }

    /**
     * Global DSAP gateway endpoints for partner seamless auth (token-auth).
     */
    object PartnerSession {
        const val DEV_1 = "https://gatewaydsapdev1.marriott.com"
        const val DEV_2 = "https://gatewaydsapdev2.marriott.com"
        const val TST_1 = "https://gatewaydsaptst1.marriott.com"
        const val TST_2 = "https://gatewaydsaptst2.marriott.com"
        const val UAT_1 = "https://gatewaydsapuat1.marriott.com"
        const val UAT_2 = "https://gatewaydsapuat2.marriott.com"
        const val STG_1 = "https://gatewaydsapstg1.marriott.com"
        const val PERF = "https://gatewaydsapprf1.marriott.com"
        const val PERF2 = "https://gatewaydsapprf2.marriott.com"
        const val PROD = "https://gatewaydsapprd.marriott.com"
        const val WRM = "http://localhost:8080"
    }

    /**
     * CMS GraphQL endpoints.
     */
    object CMS {
        const val DEV = "https://dxp-dev.marriott.com.cn/api/subgraph"
        const val TEST = "https://dxp-test.marriott.com.cn/api/subgraph"
        const val STG = "https://dxp-stg.marriott.com.cn/api/subgraph"
        const val PERF = "https://dxp-perf.marriott.com.cn/api/subgraph"
        const val PROD = "https://dxp.marriott.com.cn/api/subgraph"
    }
}
