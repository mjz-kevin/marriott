package com.marriott.mrt.core.network.services.autosuggestions;

import java.util.ArrayList;

/**
 * Created by abarb345 on 1/5/16.
 */
public class AutoSuggestionsBodyParamsHelper {

    /**
     * This is the default helper to build the suggestions request body params.
     *
     * @param characters
     *         The typed in characters the user is searching for
     *
     * @return SuggestionsRequestBodyParams
     */
    public static AutoSuggestionsBodyParams buildSuggestionsRequest(String characters) {
        ArrayList<String> suggestionTypes = new ArrayList<>();

        suggestionTypes.add(AutoSuggestionsBodyParams.SUGGESTION_TYPE_CITY);
        suggestionTypes.add(AutoSuggestionsBodyParams.SUGGESTION_TYPE_AIRPORT);
        suggestionTypes.add(AutoSuggestionsBodyParams.SUGGESTION_TYPE_COUNTRY);
        suggestionTypes.add(AutoSuggestionsBodyParams.SUGGESTION_TYPE_POI);
        suggestionTypes.add(AutoSuggestionsBodyParams.SUGGESTION_TYPE_PROPERTY);

        return new AutoSuggestionsBodyParams.Builder().setCharacters(characters)
                .setSuggestionTypes(suggestionTypes).build();
    }
}