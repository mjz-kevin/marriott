package com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.IncludeParam;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.services.search_results.SearchResultsService;
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.response.LowestAvailableRatesResponse;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class LowestAvailableRatesRequest extends DSAPNetworkRequest implements
        Callback<LowestAvailableRatesResponse> {

    public static final String SORT_DISTANCE = "+distance";
    public static final String SORT_LOWEST_PRICE = "+price";
    public static final String SORT_HIGHEST_PRICE = "-price";
    public static final String SORT_CITY = "+city";
    public static final String SORT_GUEST_RATINGS = "-guest-ratings";
    public static final String SORT_POINTS = "+points,+price";
    public static final String SORT_RECOMMENDED ="recommended";
    public static final String SORT_BRAND = "+brand";
    public static final String SORT_COUNTRY = "+country";
    public static final String SORT_STATE = "+state";
    private static final String TAG = LowestAvailableRatesRequest.class.getSimpleName();

    private LowestAvailableRatesRequest(String senderTag, Priority priority, Boolean isAsync,
                                        Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                        NetworkParams networkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                networkParams);
    }

    @Override
    public Class getNetworkResponseClass() {
        return LowestAvailableRatesResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        LowestAvailableRatesRequestNetworkParams params =
                (LowestAvailableRatesRequestNetworkParams) getNetworkParams();

        SearchResultsService service = getRestAdapter().create(SearchResultsService.class);

        Call<LowestAvailableRatesResponse> call = service.getLowestAvailableRates(
                params.sort, params.offset, params.limit, params.include, params.bodyParams);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<LowestAvailableRatesResponse> response = call.execute();
                onResponse(call, response);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting response - ", e);
                onFailure(call, e);
            }
        }

    }

    @Override
    public void onResponse(Call<LowestAvailableRatesResponse> call,
                           Response<LowestAvailableRatesResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<LowestAvailableRatesResponse> call, Throwable t) {
        super.onFailure(new LowestAvailableRatesResponse());
    }

    private static class LowestAvailableRatesRequestNetworkParams extends NetworkParams {
        private String sort;
        private String include;
        private LowestAvailableRatesBodyParams bodyParams;

        private int offset;
        private int limit;

        public LowestAvailableRatesRequestNetworkParams() {
            super();
            bodyParams = new LowestAvailableRatesBodyParams();
        }

    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private LowestAvailableRatesRequestNetworkParams mLowestAvailableRatesRequestNetworkParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mLowestAvailableRatesRequestNetworkParams = new LowestAvailableRatesRequestNetworkParams();
        }

        public Builder setSort(String sortOrder) {
            mLowestAvailableRatesRequestNetworkParams.sort = sortOrder;
            return this;
        }

        public Builder setIncludeParams(IncludeParam includeParam) {
            mLowestAvailableRatesRequestNetworkParams.include = includeParam == null ? null : includeParam.getIncludeParamaters();
            return this;
        }

        public Builder addBodyParams(LowestAvailableRatesBodyParams lowestAvailableRatesBodyParams) {
            mLowestAvailableRatesRequestNetworkParams.bodyParams = lowestAvailableRatesBodyParams;
            return this;
        }

        public Builder setLimit(int limit) {
            mLowestAvailableRatesRequestNetworkParams.limit = limit;
            return this;
        }

        public Builder setOffset(int offset) {
            mLowestAvailableRatesRequestNetworkParams.offset = offset;
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public LowestAvailableRatesRequest build() {
            return new LowestAvailableRatesRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration,
                    mLowestAvailableRatesRequestNetworkParams);
        }
    }
}
