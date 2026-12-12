import argparse
import json
import logging
import requests
import hashlib
import sys
import urllib3

BUF_SIZE=65536

root = logging.getLogger()
root.setLevel(logging.DEBUG)

handler = logging.StreamHandler(sys.stdout)
handler.setLevel(logging.DEBUG)
formatter = logging.Formatter('%(asctime)s - %(name)s - %(levelname)s - %(message)s')
handler.setFormatter(formatter)
root.addHandler(handler)
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

def parse_arguments():
    parser = argparse.ArgumentParser(description='Runs Appdome/APK Feature Set Validation commands')
    parser.add_argument('-a', '--app', required=True, metavar='application_file', help='File Path to AppDome-ified APK')
    parser.add_argument('-fs', '--fusion_set_id', required=True, metavar='fusion_set_id_value',
                        help='Appdome Fusion Set id. '
                             'Default for Android is environment variable APPDOME_ANDROID_FS_ID. '
                             'Default for iOS is environment variable APPDOME_IOS_FS_ID')

    parser.add_argument('-key', '--api_key', required=True, metavar='api_key', help=f"Appdome API key. Default is environment variable ''")
    parser.add_argument('-t', '--team_id', required=True, metavar='team_id', help=f"Appdome team id. Default is environment variable ''")
    parser.add_argument('-v', '--verbose', action='store_true', help='Show debug logs')
    parser.add_argument('--task_id', required=False, metavar='task_id_value', help='Build id on Appdome')
    parser.add_argument('--trusted_certificate', required=True, metavar='features', help='File path to JSON file with features list')
    parser.add_argument('--insecure', action='store_false', help='Disable TLS verification to AppDome')
    parser.add_argument('--certificate', default='', required=False, help='Path to Certificate file if dynamic pull not required.')
    return parser.parse_args()

def matchAllFeatures(sourceCertificate, targetCertificate):
    for sourceBuildTab in sourceCertificate["certificate"]["build_tabs"]:
        for sourcePluginCollection in sourceBuildTab["services"]:
            #Find matching plugin collection in targetCertificate
            matchedBuildTab = False
            for targetBuildTab in targetCertificate["certificate"]["build_tabs"]:
                for targetPluginCollection in targetBuildTab["services"]:
                    if targetPluginCollection["service_name"] == sourcePluginCollection["service_name"]:
                        matchedBuildTab = True
                        #Validate plugins and parameters

                        for sourcePlugin in sourcePluginCollection["plugins"]:
                            matchedPlugin = False
                            for targetPlugin in targetPluginCollection["plugins"]:
                                if sourcePlugin == targetPlugin:
                                    matchedPlugin = True

                            if not matchedPlugin:
                                logging.fatal("Unmatched plugin in service '%s': '%s'.  To correct this, ensure the plugin '%s' is enabled in both the trusted set and current set." % (targetPluginCollection["service_name"], sourcePlugin, sourcePlugin))
                                exit(1)

                        for sourceParameter in sourcePluginCollection["parameters"]:
                            matchedParameter = False
                            for targetParameter in targetPluginCollection["parameters"]:
                                if sourceParameter == targetParameter:
                                    matchedParameter = True

                            if not matchedParameter:
                                logging.fatal("Unmatched parameter in service '%s': '%s'.  To correct this, ensure the parameter '%s' is enabled in both the trusted set and current set." % (targetPluginCollection["service_name"], sourceParameter, sourceParameter))
                                exit(1)

            if not matchedBuildTab:
                logging.fatal("Unmatched plugin collection service name.  To correct this, ensure the fusion set includes '%s' in both the trusted set and current set." % sourcePluginCollection["service_name"])
                exit(1)

def main():
    args = parse_arguments()
    appdomeCertificate = ""

    if args.certificate == '':

        #Get AppDome Certificate for supplied Task ID
        logging.info("Retrieving certificate from AppDome...")
        r = requests.get("https://fusion.appdome.com/api/v1/tasks/%s/certificate-json?team_id=%s" % (args.task_id, args.team_id),
            headers = {"Accept":"application/json","Authorization":args.api_key}, verify=args.insecure)
        
        if r.status_code != 200:
            logging.fatal("Failed to retrieve Certificate with provided task ID and team ID.  Response Code: %d" % r.status_code)
            exit(1)

        appdomeCertificate = r.json()
    else:
        with open(args.certificate, 'r') as cert:
            appdomeCertificate = json.loads(cert.read())

    #appdomeCertificate["certificate"]["fusion_set_id"] = "1234-fake-fusionset-id"
    #appdomeCertificate["certificate"]["build_tabs"][0]["services"][0]["plugins"][0] = "PreventAllVulnerabilities"
    #appdomeCertificate["certificate"]["build_tabs"][0]["services"][0]["parameters"][0] = "superS3cure"
    #appdomeCertificate["certificate"]["build_tabs"][0]["services"][0]["service_name"] = "ThisIsTheBestServiceAvailable"
    #print(json.dumps(appdomeCertificate))

    logging.info("Certificate retrieved.")

    #Compare SHA256sums of local APK and AppDome's recorded checksum
    logging.info("Validating checksums")
    apk_checksum = hashlib.sha256()
    with open(args.app, 'rb') as f:
        while True:
            data = f.read(BUF_SIZE)
            if not data:
                break
            apk_checksum.update(data)

    #print("APK CheckSum: {0}".format(apk_checksum.hexdigest()))
    if apk_checksum.hexdigest() != appdomeCertificate["certificate"]["final_app_checksum"]:
        logging.fatal("APK integrity could not be verified.  Failed checksum validation.")
        exit(1)

    logging.info("Checksum verification success!")

    #Compare Fusion Set ID supplied in pipeline with Trusted Fusion Set ID and Compare feature by feature to ensure integrity
    with open(args.trusted_certificate) as f:
        trusted_certificate = json.load(f)
        logging.info("Validating Fusion Set ID...")
        if appdomeCertificate["certificate"]["fusion_set_id"] != trusted_certificate["certificate"]["fusion_set_id"]:
            logging.fatal("The fusion set used by this build (%s) does not match the trusted fusion set ID (%s)." % (appdomeCertificate["certificate"]["fusion_set_id"], trusted_certificate["certificate"]["fusion_set_id"]))
            exit(1)
            
        logging.info("Fusion Set ID Validated.")

        #Compare feature by feature to ensure integrity
        logging.info("Ensuring all enabled features are allowed by trusted certificate...")
        matchAllFeatures(appdomeCertificate, trusted_certificate)
        logging.info("Ensuring all features in trusted certificate are accounted for...")
        matchAllFeatures(trusted_certificate, appdomeCertificate)
        
        logging.info("All features verified!")

if __name__ == '__main__':
    main()
