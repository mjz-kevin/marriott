package com.marriott.mrt.core.network.services.trips.request;

import android.content.Context;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.network.request.BaseNetworkRequestBuilder;
import com.marriott.mrt.core.network.request.DSAPNetworkRequest;
import com.marriott.mrt.core.network.request.NetworkParams;
import com.marriott.mrt.core.network.request.NetworkRequest.NetworkResponseCallback;
import com.marriott.mrt.core.network.request.NetworkRequestSender;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.common.models.trips.Code;
import com.marriott.mrt.core.network.services.common.models.trips.DeliveryMethods;
import com.marriott.mrt.core.network.services.guests.response.PostGuestsResponse;
import com.marriott.mrt.core.network.services.trips.response.PostTripBookResponse;
import com.marriott.mrt.core.network.v3.services.trips.TripsV3Service;
import com.marriott.mrt.features.book_stay.reservation.model.Guest;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

public class PostTripsBookRequest extends DSAPNetworkRequest implements Callback<PostTripBookResponse>, NetworkResponseCallback {
    private static final String TAG = PostTripsBookRequest.class.getSimpleName();

    private PostTripsBookRequest(String senderTag, Priority priority, Boolean isAsync,
                                 Boolean cacheResponse, long cacheExpiration, long cacheUpdateExpiration,
                                 PostTripsBookingRequestNetworkParams postTripsRequestNetworkParams) {
        super(senderTag, priority, isAsync, cacheResponse, cacheExpiration, cacheUpdateExpiration,
                postTripsRequestNetworkParams);
    }

    private static class PostTripsBookingRequestNetworkParams extends NetworkParams {
        private final PostTripsBookingRequestBodyParams bodyParams;
        private int numberOfGuests;
        private String accertifyTransactionId;
        private String inAuthTransactionId;

        public PostTripsBookingRequestNetworkParams() {
            super();
            bodyParams = new PostTripsBookingRequestBodyParams();
        }
    }

    public static class Builder extends BaseNetworkRequestBuilder<Builder> {
        private final PostTripsBookingRequestNetworkParams mRequestParams;

        public Builder(NetworkRequestSender networkRequestSender) {
            super(networkRequestSender);
            mRequestParams = new PostTripsBookingRequestNetworkParams();
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public PostTripsBookRequest build() {
            return new PostTripsBookRequest(senderTag, priority, isAsync, cacheResponse,
                    cacheExpiration, updateCacheExpiration, mRequestParams);
        }

        public Builder setPaymentMethod(List<PaymentMethodBodyParams> paymentMethods) {
            mRequestParams.bodyParams.setPaymentMethods(paymentMethods);
            return this;
        }

        public Builder setNotification(boolean sendEmailNotification, String emailAddress) {
            HashMap<String, Object> notifications = new HashMap<>();
            notifications.put(PostTripsBookingRequestBodyParams.NOTIFICATION_TYPE,
                    new Code(PostTripsBookingRequestBodyParams.NOTIFICATION_TYPE_ECONFO));
            notifications.put(PostTripsBookingRequestBodyParams.SEND_EMAIL_NOTIFICATION,
                    sendEmailNotification);
            if (StringUtils.isNotEmpty(emailAddress)) {
                Code notificationCode = new Code(PostTripsBookingRequestBodyParams.NOTIFICATION_EMAIL);
                List<DeliveryMethods> deliveryMethodsList = new ArrayList<>();
                List<String> emailList = new ArrayList<>();
                emailList.add(emailAddress);
                deliveryMethodsList.add(new DeliveryMethods(emailList, notificationCode));
                notifications.put(PostTripsBookingRequestBodyParams.DELIVERY_METHODS,
                        deliveryMethodsList);
            }
            mRequestParams.bodyParams.setNotifications(notifications);
            return this;
        }

        public Builder setAgent(AgentBodyParams agentBodyParams) {
            mRequestParams.bodyParams.setAgent(agentBodyParams);
            return this;
        }

        public Builder setCartId(String cartId) {
            mRequestParams.bodyParams.setCartId(cartId);
            return this;
        }

        public Builder setGuestId(String guestId) {
            mRequestParams.bodyParams.setGuestsId(guestId);
            return this;
        }

        public Builder setAccertifyTransactionId(String transactionId) {
            mRequestParams.accertifyTransactionId = transactionId;
            return this;
        }

        public Builder setInAuthTransactionId(String inAuthId) {
            mRequestParams.inAuthTransactionId = inAuthId;
            return this;
        }

        /**
         * Set the number of guests to populate in the {@link Guest} object when building a Guest
         * ID. This is done only to support loyalty outages, when it is necessary to manually build
         * a Guest ID.
         *
         * @param numberOfGuests
         * @return
         */
        public Builder setNumberOfGuests(int numberOfGuests) {
            mRequestParams.numberOfGuests = numberOfGuests;
            return this;
        }

        public Builder setTermsAndCondition(boolean flag) {
            mRequestParams.bodyParams.setAcceptedTermsAndConditions(flag);
            return this;
        }

        public Builder setDeductPoints(boolean flag) {
            mRequestParams.bodyParams.setDeductPoints(flag);
            return this;
        }

        public Builder setPropertyGmtOffset(String propertyGmtOffset) {
            mRequestParams.bodyParams.setPropertyGmtOffset(propertyGmtOffset);
            return this;
        }

        public Builder setCertificates(List<CertificateBodyParams> certificates) {
            mRequestParams.bodyParams.setCertificates(certificates);
            return this;
        }
    }

    @Override
    public Class getNetworkResponseClass() {
        return PostTripBookResponse.class;
    }

    @Override
    public void makeNetworkRequest(Retrofit restAdapter, Context context) {
        super.makeNetworkRequest(restAdapter, context);

        PostTripsBookingRequestNetworkParams params = (PostTripsBookingRequestNetworkParams) getNetworkParams();
        makeReservationInMarriottOrRitz(restAdapter, params);
    }

    private void makeReservationInMarriottOrRitz(Retrofit restAdapter, PostTripsBookingRequestNetworkParams params) {
        Call<PostTripBookResponse> call = restAdapter.create(TripsV3Service.class)
                .bookTrip(params.bodyParams.getBodyParams(), params.accertifyTransactionId,
                        params.inAuthTransactionId);

        Boolean isAsync = getIsAsync();
        if (isAsync != null && isAsync) {
            call.enqueue(this);
        } else {
            try {
                Response<PostTripBookResponse> results = call.execute();
                onResponse(call, results);
            } catch (IOException e) {
                TLogger.e(TAG, "makeNetworkRequest: error getting PostTrips - ", e);
                onFailure(call, e);
            }
        }
    }

    @Override
    public void onResponse(Call<PostTripBookResponse> call, Response<PostTripBookResponse> response) {
        super.onResponse(response);
    }

    @Override
    public void onFailure(Call<PostTripBookResponse> call, Throwable t) {
        super.onFailure(new PostTripBookResponse());
    }

    @Override
    public void onNetworkResponse(NetworkResponse networkResponse) {
        PostTripsBookingRequestNetworkParams params =
                (PostTripsBookingRequestNetworkParams) getNetworkParams();

        if (networkResponse instanceof PostGuestsResponse) {
            if (networkResponse.isHttpStatusCodeSuccess()) {
                // set guest ID to params before making the PostTripsBookRequest call
                params.bodyParams.setGuestsId(((PostGuestsResponse) networkResponse).getGuestId());
            }
        }

        makeReservationInMarriottOrRitz(getRestAdapter(), params);
    }
}
