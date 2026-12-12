"""
This Python script uses the Prometheus API client to fetch Embrace Data, format it, and save it as CSV files in
the /embraceData/ path. Each metric is stored as a separate CSV file. This is done because different metrics may
require different columns and/or value types, so keeping them separate ensures the data is organized and will be easier
to pull into any analytics system later.

Embrace API Docs - https://embrace.io/docs/embrace-api/
Prometheus Docs - https://prometheus-api-client-python.readthedocs.io/en/master/source/prometheus_api_client.html
Pandas Docs - https://pandas.pydata.org/docs/user_guide/index.html#user-guide
"""

from datetime import datetime
from datetime import timedelta
from datetime import timezone

from prometheus_api_client import PrometheusConnect
from prometheus_api_client.utils import parse_datetime

import pandas as pd
import json
import os.path

JSON_VALUES = "values"
JSON_METRIC = "metric"
JSON_APP_VERSION = "app_version"
JSON_OS_VERSION = "os_version"
JSON_DEVICE_MODEL_TOP_N_MARKET_NAME = "top_n_market_name"
JSON_DURATION_BUCKET = "duration_bucket"
JSON_TRACE_DURATION_BUCKET = "root_span_duration_bucket"
JSON_TRACE_OUTCOME = "root_span_outcome"
JSON_TRACE_NAME = "__name__"

COL_DATE = "date"
COL_APP_VERSION = "app_version"
COL_OS_VERSION = "os_version"
COL_DEVICE_MODEL = "device_model"
COL_DAILY_CRASHES_TOTAL = "daily_crashes_total"
COL_DAILY_CRASHES_BY_DEVICE_TOTAL = "daily_crashes_by_device_total"
COL_DAILY_SESSIONS_TOTAL = "daily_sessions_total"
COL_DAILY_SESSIONS_BY_DEVICE_TOTAL = "daily_sessions_by_device_total"
COL_DURATION_BUCKET = "duration_bucket_milliseconds"
COL_TRACES_TOTAL = "traces_total"
COL_TRACE_OUTCOME = "trace_outcome"
COL_TRACE_NAME = "trace_name"

START_TIME = parse_datetime('1d')
END_TIME = parse_datetime('now')
STEP_HOUR = 3600
MIN_DATE = (datetime.now(timezone.utc) - timedelta(days=365)).date()

# Embrace AppIds
APP_ID_AND_PROD = 'j45Jo'
APP_ID_IOS_PROD = 'U4a9a'

SAVE_PATH = "./embraceData/"

"""
Add file names to be renamed here. This is useful if we want to change where data is stored without losing
the history of all of that data. Once a file name has been renamed, it can be removed from this dictionary
at any point in the future.
"""
RENAME_FILE_NAMES = {
	# "new file name" : "original file name"
}

"""
Add file names to be deleted here. This is useful if we want to delete a file, possibly because we no longer
collect data for that metric. Once a file has been deleted, it can be removed from this list at any point
in the future.
"""
DELETE_FILE_NAMES = [
    # example: daily_file_name_android.csv
]

"""
Add individual Android trace total queries to fetch here
"""
TRACES_TOTAL_QUERIES_AND = {
	"daily_traces_total_startup",
	"daily_traces_total_launch_screen",
	"daily_traces_total_join_screen",
	"daily_traces_total_login_screen"
}

"""
Add individual iOS trace total queries to fetch here
"""
TRACES_TOTAL_QUERIES_IOS = {
	"daily_traces_total_startup",
	"daily_traces_total_join_screen"
}

prom = PrometheusConnect(
	url = 'https://api.embrace.io/metrics',
	headers = {'Authorization': 'Bearer 60113a27391143f589a2519aad2cf23a'},
	disable_ssl = False) # optionally disable SSL to use proxy/Charles snooping


def captureDailyCrashesTotal(app_id, file_name):
	df = fetchAndNormalizeDataFrame(
		'daily_crashes_total_custom{app_id="' + app_id + '"}',
		[JSON_VALUES],
		[[JSON_METRIC, JSON_APP_VERSION], [JSON_METRIC, JSON_OS_VERSION]],
		[COL_DATE, COL_DAILY_CRASHES_TOTAL, COL_APP_VERSION, COL_OS_VERSION])
	df = concatAndFilterNewData(file_name, df)
	saveCSV(df, file_name)


def captureDailyCrashesByDeviceTotal(app_id, file_name):
	df = fetchAndNormalizeDataFrame(
		'daily_crashes_by_device_app_total{app_id="' + app_id + '"}',
		[JSON_VALUES],
		[[JSON_METRIC, JSON_DEVICE_MODEL_TOP_N_MARKET_NAME], [JSON_METRIC, JSON_APP_VERSION]],
		[COL_DATE, COL_DAILY_CRASHES_BY_DEVICE_TOTAL, COL_DEVICE_MODEL, COL_APP_VERSION])
	df = concatAndFilterNewData(file_name, df)
	saveCSV(df, file_name)


def captureDailySessionsTotal(app_id, file_name):
	df = fetchAndNormalizeDataFrame(
		'daily_sessions_total_custom{app_id="' + app_id + '"}',
		[JSON_VALUES],
		[[JSON_METRIC, JSON_APP_VERSION], [JSON_METRIC, JSON_OS_VERSION]],
		[COL_DATE, COL_DAILY_SESSIONS_TOTAL, COL_APP_VERSION, COL_OS_VERSION])
	df = concatAndFilterNewData(file_name, df)
	saveCSV(df, file_name)


def captureDailySessionsByDeviceTotal(app_id, file_name):
	df = fetchAndNormalizeDataFrame(
		'daily_sessions_by_device_app_total{app_id="' + app_id + '"}',
		[JSON_VALUES],
		[[JSON_METRIC, JSON_DEVICE_MODEL_TOP_N_MARKET_NAME], [JSON_METRIC, JSON_APP_VERSION]],
		[COL_DATE, COL_DAILY_SESSIONS_BY_DEVICE_TOTAL, COL_DEVICE_MODEL, COL_APP_VERSION])
	df = concatAndFilterNewData(file_name, df)
	saveCSV(df, file_name)


def captureDailyNetworkRequestTotals(query, file_name, col_request_data):
	"""
	All of the custom metric Network Total queries work the same, so this method accepts the dynamic values for
	each network request (the name of the query and the name of the column with the network total value) to fetch
	the data.
	"""
	df = fetchAndNormalizeDataFrame(
		query,
		[JSON_VALUES],
		[[JSON_METRIC, JSON_APP_VERSION]],
		[COL_DATE, col_request_data, COL_APP_VERSION])
	df = concatAndFilterNewData(file_name, df)
	saveCSV(df, file_name)


def captureDailyNetworkRequestDurationTotals(query, file_name, col_request_data):
	"""
	All of the custom metric Network Total queries with duration data work the same, so this method accepts the dynamic
	values for each network request (the name of the query and the name of the column with the network total value) to
	fetch the data.
	"""
	df = fetchAndNormalizeDataFrame(
		query,
		[JSON_VALUES],
		[[JSON_METRIC, JSON_APP_VERSION], [JSON_METRIC, JSON_DURATION_BUCKET]],
		[COL_DATE, col_request_data, COL_APP_VERSION, COL_DURATION_BUCKET])
	df = concatAndFilterNewData(file_name, df)
	saveCSV(df, file_name)


def captureDailyTracesTotals(app_id, traces_total_queries):
	fileSuffix = "_android.csv"
	if (app_id == APP_ID_IOS_PROD):
		fileSuffix = "_ios.csv"

	for tracesTotalQuery in traces_total_queries:
		fileName = tracesTotalQuery + fileSuffix
		df = fetchAndNormalizeDataFrame(
			tracesTotalQuery + '{app_id="' + app_id + '"}',
			[JSON_VALUES],
			[[JSON_METRIC, JSON_APP_VERSION], [JSON_METRIC, JSON_TRACE_DURATION_BUCKET], [JSON_METRIC, JSON_TRACE_OUTCOME]],
			[COL_DATE, COL_TRACES_TOTAL, COL_APP_VERSION, COL_DURATION_BUCKET, COL_TRACE_OUTCOME])
		df = concatAndFilterNewData(fileName, df)
		saveCSV(df, fileName)

	# capture all traces together
	tracesTotalAllQuery = "daily_traces_total_all"
	fileName = tracesTotalAllQuery + fileSuffix
	df = fetchAndNormalizeDataFrame(
		tracesTotalAllQuery + '{app_id="' + app_id + '"}',
		[JSON_VALUES],
		[[JSON_METRIC, JSON_APP_VERSION], [JSON_METRIC, JSON_TRACE_DURATION_BUCKET], [JSON_METRIC, JSON_TRACE_NAME], [JSON_METRIC, JSON_TRACE_OUTCOME]],
		[COL_DATE, COL_TRACES_TOTAL, COL_APP_VERSION, COL_DURATION_BUCKET, COL_TRACE_NAME, COL_TRACE_OUTCOME])
	df = concatAndFilterNewData(fileName, df)
	saveCSV(df, fileName)


def fetchAndNormalizeDataFrame(query, record_path, meta, columns):
	"""
	Use the Prometheus API client to fetch data using the provided query using START_TIME, END_TIME, and STEP_HOUR
	as filters. This will normalize the fetched data based on the record_path, meta, and columns specified. Part of
	that normalization is formatting the date column as well.
	record_path - list of json elements that contain the data we want
	meta - mapping of how to extract data from the provided record_path values
	columns - the columns we want to map the above json data into for the returned DataFrame
	"""
	# fetch fresh data
	df = None
	try:
		embrace_data = prom.custom_query_range(
			query,
			start_time=START_TIME,
			end_time=END_TIME,
			step=STEP_HOUR
		)
		print(query, len(embrace_data))

		# normalize data for csv
		df = pd.json_normalize(embrace_data,
			record_path=record_path,
			meta=meta,
			errors="ignore")
		df.columns = columns

		# remove rows with missing/invalid data
		df = df.dropna(axis=0, how='any', subset=None, inplace=False)

		# convert seconds timestamp to datetime date
		df[COL_DATE] = pd.to_datetime(df[COL_DATE], unit='s').dt.date

	except Exception as e:
		# handle exceptions, typically an API call failure
		print("Failed to fetch data for query:", query, "\nException:", e)

	return df


def concatAndFilterNewData(file_name, df):
	"""
	If a file matching the provided file_name exists, this will open it and add the new DataFrame (df) to
	the top of the file. If no file matching file_name exists, this will create it with the data from df.
	Any data older than MIN_DATE will be removed from the returned DataFrame.
	"""
	if df is None or df.empty:
		# if there's no dataframe (likely due to API failure) or not data, then do nothing
		return df

	try:
		savedFileName = getSavedFileName(file_name)
		if os.path.isfile(SAVE_PATH + savedFileName):
			existingDf = pd.read_csv(SAVE_PATH + savedFileName)
			existingDf[COL_DATE] = pd.to_datetime(existingDf[COL_DATE]).dt.date

			if existingDf.at[0, COL_DATE] == df.at[0, COL_DATE]:
				print(savedFileName, "Already updated - using existing file")
				df = existingDf
			else :
				print("Updating", savedFileName)
				df = pd.concat([df, existingDf])
		else:
			print("First fetch - no existing", savedFileName)
	except Exception as e:
		# handle exceptions, typically an empty or invalid file format
		print("Failed to open or concatenate existing file:", file_name, "\nException:", e)

	try :
		# remove entries older than MIN_DATE
		df = df[df.date > MIN_DATE]

		# remove rows where the app_version contains a dash character, indicating it's a test or debug build
		df = df[~df[COL_APP_VERSION].str.contains('-')]
	except Exception as e:
		# handle exception, typically missing data
		print("Failed to remove older entries:", file_name, "\nException:", e)

	return df


def saveCSV(df, file_name):
	"""
	Save the provided DataFrame (df) to the specified file_name. This will save the file in the SAVE_PATH
	directory, creating the directory if it doesn't already exist.
	"""
	if df is not None:
		if not os.path.exists(SAVE_PATH):
			os.mkdir(SAVE_PATH)
		df.to_csv(SAVE_PATH + file_name, index=False)


def getSavedFileName(new_file_name):
	"""
	Get the previously saved file name. If we're renaming a file, this will check if the new file name
	has already been used/saved previously and return that if so. Otherwise this will check if the
	old/original file name was previously saved and return that if so. Finally, if both the new and old
	file name don't yet exist, this will just return the new file name.
	"""
	# check if new_file_name file exists (new file name already being used) - return if so
	if os.path.isfile(SAVE_PATH + new_file_name):
		return new_file_name

	# check if old file name exists (old file name previously used) - return if so
	old_file_name = RENAME_FILE_NAMES.get(new_file_name, new_file_name)
	if os.path.isfile(SAVE_PATH + old_file_name):
		return old_file_name

	# both new and old file don't exist - use new file name
	return new_file_name


def deleteOldFiles():
	"""
	Delete old Embrace metric files. To prevent the loss of data due to unexpected errors or exceptions,
	all files from previous Github Action runs are carried forward. This function is used to delete any of
	these files we no longer want to carry forward into our stored CSV data. This can include metrics we
	no longer collect or files that have been renamed.
	"""
	# delete files marked for deletion
	for deleteFileName in DELETE_FILE_NAMES:
		if os.path.isfile(SAVE_PATH + deleteFileName):
			os.remove(SAVE_PATH + deleteFileName)
			if not os.path.isfile(SAVE_PATH + deleteFileName):
				print("Deleted old file: ", deleteFileName)

	# delete previous version of files that have been renamed
	for newFileName in RENAME_FILE_NAMES:
		if os.path.isfile(SAVE_PATH + newFileName):
			# new file has been created - check if old file still exists and delete it
			oldFileName = RENAME_FILE_NAMES[newFileName]
			if os.path.isfile(SAVE_PATH + oldFileName):
				os.remove(SAVE_PATH + oldFileName)
				if not os.path.isfile(SAVE_PATH + oldFileName):
					print("Deleted old file: ", oldFileName)


def captureDailyNetworkRequestTotalsAndroid():
	androidNetworkRequestDurationQueries = {
		# embrace API query : main csv column label
		"daily_network_requests_postv2oauth2token_200_durations_total": "daily_post_v2_oauth2_token_200",
		"daily_network_requests_postAndroidEAASignInUserWithoutMFA_gql_200_durations_total": "daily_post_eaaSignInWithoutMFA_gql_200",
		"daily_network_requests_postAndroidTripDetails_gql_200_durations_total": "daily_post_tripDetails_gql_200",
		"daily_network_requests_postAndroidTrips_gql_200_durations_total": "daily_post_trips_gql_200",
		"daily_network_requests_postAndroidLowestAvailableRateByGeolocation_gql_200_durations_total": "daily_post_larByGeoLocation_gql_200",
		"daily_network_requests_postAndroidLowestAvailableRateByPropertyIds_gql_200_durations_total": "daily_post_larByPropertyIds_gql_200",
		"daily_network_requests_postAndroidLowestAvailableRateByLocation_gql_200_durations_total": "daily_post_larByLocation_gql_200",
		"daily_network_requests_postV2QueriesLowestAvailableRates_200_durations_total": "daily_post_v2_queries_lar_200",
		"daily_network_requests_postv2carts_200_durations_total": "daily_post_v2_carts_200",
		"daily_network_requests_postv3trips_200_durations_total": "daily_post_v3_trips_200"
	}

	androidNetworkRequestTotalQueries = {
		# embrace API query : main csv column label
		"daily_network_requests_postv2oauth2token_400_total": "daily_post_v2_oauth2_token_400",
		"daily_network_requests_postv2oauth2token_500_total": "daily_post_v2_oauth2_token_500",
		"daily_network_requests_postAndroidEAASignInUserWithoutMFA_gql_400_total": "daily_post_eaaSignInUserWithoutMFA_gql_400",
		"daily_network_requests_postAndroidEAASignInUserWithoutMFA_gql_500_total": "daily_post_eaaSignInUserWithoutMFA_gql_500",
		"daily_network_requests_postAndroidTripDetails_gql_400_total": "daily_post_tripDetails_gql_400",
		"daily_network_requests_postAndroidTripDetails_gql_500_total": "daily_post_tripDetails_gql_500",
		"daily_network_requests_postAndroidTrips_gql_400_total": "daily_post_trips_gql_400",
		"daily_network_requests_postAndroidTrips_gql_500_total": "daily_post_trips_gql_500",
		"daily_network_requests_postAndroidLowestAvailableRateByGeolocation_gql_400_total": "daily_post_larByGeoLocation_gql_400",
		"daily_network_requests_postAndroidLowestAvailableRateByGeolocation_gql_500_total": "daily_post_larByGeoLocation_gql_500",
		"daily_network_requests_postAndroidLowestAvailableRateByPropertyIds_gql_400_total": "daily_post_larByPropertyIds_gql_400",
		"daily_network_requests_postAndroidLowestAvailableRateByPropertyIds_gql_500_total": "daily_post_larByPropertyIds_gql_500",
		"daily_network_requests_postAndroidLowestAvailableRateByLocation_gql_400_total": "daily_post_larByLocation_gql_400",
		"daily_network_requests_postAndroidLowestAvailableRateByLocation_gql_500_total": "daily_post_larByLocation_gql_500",
		"daily_network_requests_postV2QueriesLowestAvailableRates_400_total": "daily_post_v2_queries_lar_400",
		"daily_network_requests_postV2QueriesLowestAvailableRates_500_total": "daily_post_v2_queries_lar_500",
		"daily_network_requests_postv2carts_400_total": "daily_post_v2_carts_400",
		"daily_network_requests_postv2carts_500_total": "daily_post_v2_carts_500",
		"daily_network_requests_postv3trips_400_total": "daily_post_v3_trips_400",
		"daily_network_requests_postv3trips_500_total": "daily_post_v3_trips_500"
	}

	for networkRequestDurationQuery in androidNetworkRequestDurationQueries:
		captureDailyNetworkRequestDurationTotals(
			networkRequestDurationQuery + '{app_id="' + APP_ID_AND_PROD + '"}',
			networkRequestDurationQuery + "_android.csv",
			androidNetworkRequestDurationQueries[networkRequestDurationQuery]
		)

	for networkRequestTotalQuery in androidNetworkRequestTotalQueries:
		captureDailyNetworkRequestTotals(
			networkRequestTotalQuery + '{app_id="' + APP_ID_AND_PROD + '"}',
			networkRequestTotalQuery + "_android.csv",
			androidNetworkRequestTotalQueries[networkRequestTotalQuery]
		)


def captureDailyNetworkRequestTotalsiOS():
	iOSNetworkRequestDurationQueries = {
		# embrace API query : main csv column label
		"daily_network_requests_postv2oauth2token_200_durations_total": "daily_post_v2_oauth2_token_200",
		"daily_network_requests_postV2QueriesLowestAvailableRates_200_durations_total": "daily_post_v2_queries_lar_200",
		"daily_network_requests_postV2QueriesTrips_200_durations_total": "daily_post_v2_queries_trips_200",
		"daily_network_requests_postv2carts_200_durations_total": "daily_post_v2_carts_200",
		"daily_network_requests_postv3trips_200_durations_total": "daily_post_v3_trips_200"
	}

	iOSNetworkRequestTotalQueries = {
		# embrace API query : main csv column label
		"daily_network_requests_postv2oauth2token_400_total": "daily_post_v2_oauth2_token_400",
		"daily_network_requests_postv2oauth2token_500_total": "daily_post_v2_oauth2_token_500",
		"daily_network_requests_postV2QueriesLowestAvailableRates_400_total": "daily_post_v2_queries_lar_400",
		"daily_network_requests_postV2QueriesLowestAvailableRates_500_total": "daily_post_v2_queries_lar_500",
		"daily_network_requests_postV2QueriesTrips_400_total": "daily_post_v2_queries_trips_400",
		"daily_network_requests_postV2QueriesTrips_500_total": "daily_post_v2_queries_trips_500",
		"daily_network_requests_postv2carts_400_total": "daily_post_v2_carts_400",
		"daily_network_requests_postv2carts_500_total": "daily_post_v2_carts_500",
		"daily_network_requests_postv3trips_400_total": "daily_post_v3_trips_400",
		"daily_network_requests_postv3trips_500_total": "daily_post_v3_trips_500"
	}

	for networkRequestDurationQuery in iOSNetworkRequestDurationQueries:
		captureDailyNetworkRequestDurationTotals(
			networkRequestDurationQuery + '{app_id="' + APP_ID_IOS_PROD + '"}',
			networkRequestDurationQuery + "_ios.csv",
			iOSNetworkRequestDurationQueries[networkRequestDurationQuery]
		)

	for networkRequestTotalQuery in iOSNetworkRequestTotalQueries:
		captureDailyNetworkRequestTotals(
			networkRequestTotalQuery + '{app_id="' + APP_ID_IOS_PROD + '"}',
			networkRequestTotalQuery + "_ios.csv",
			iOSNetworkRequestTotalQueries[networkRequestTotalQuery]
		)



# ANDROID METRICS
captureDailyCrashesTotal(APP_ID_AND_PROD, "daily_crashes_total_android.csv")
captureDailyCrashesByDeviceTotal(APP_ID_AND_PROD, "daily_crashes_by_device_app_total_android.csv")
captureDailySessionsTotal(APP_ID_AND_PROD, "daily_sessions_total_android.csv")
captureDailySessionsByDeviceTotal(APP_ID_AND_PROD, "daily_sessions_by_device_app_total_android.csv")
captureDailyTracesTotals(APP_ID_AND_PROD, TRACES_TOTAL_QUERIES_AND)
captureDailyNetworkRequestTotalsAndroid()

# IOS METRICS
captureDailyCrashesTotal(APP_ID_IOS_PROD, "daily_crashes_total_ios.csv")
captureDailyCrashesByDeviceTotal(APP_ID_IOS_PROD, "daily_crashes_by_device_app_total_ios.csv")
captureDailySessionsTotal(APP_ID_IOS_PROD, "daily_sessions_total_ios.csv")
captureDailySessionsByDeviceTotal(APP_ID_IOS_PROD, "daily_sessions_by_device_app_total_ios.csv")
captureDailyTracesTotals(APP_ID_IOS_PROD, TRACES_TOTAL_QUERIES_IOS)
captureDailyNetworkRequestTotalsiOS()

# GENERAL TASKS
deleteOldFiles()
