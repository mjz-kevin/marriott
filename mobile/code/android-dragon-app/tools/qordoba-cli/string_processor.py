import imp
from os import path
from os import makedirs
import shutil
from xml.etree import ElementTree as et

rootdir = '.'
supportedLangs = ['de', 'es', 'fr', 'ja', 'ko-rKR', 'zh']
langDirs = ['de-de', 'es-es', 'fr-fr', 'ja-jp', 'ko-kr', 'zh-chs']
missingTranslations = []
modifiedTranslations = []

appFolder = path.abspath(path.join(rootdir, "../../app/src/main/res"))
bulkDownloadFolder = path.abspath(path.join(rootdir, "bulkDownload"))

# Create Reports directory
reportsDir = rootdir + "/reports"
if path.exists(reportsDir):
    shutil.rmtree(reportsDir)
makedirs(reportsDir)

index = 0
for lang in supportedLangs:
    # valuesFolder = appFolder+'/values-'+lang
    # stringsFile = valuesFolder+'/'+'strings_10.xml'

    writerLangFolder = bulkDownloadFolder + "/" + langDirs[index]
    stringsFile = writerLangFolder + "/strings_10-" + langDirs[index] + ".xml"
    reportFile = reportsDir + "/" + lang + ".txt"

    with open(reportFile, "w") as report_file_object:
        xml_tree = et.parse(stringsFile)
        root = xml_tree.getroot()
        for item in root.findall('string'):
            if not item.text or item.text == '""':            
                missingTranslations.append(item.attrib.get("name")+'\n')
                root.remove(item)
            
            # else:
            #     if item.text.find("\\?"):
            #         # report_file_object.write(item.attrib.get("name")+'     ### \? MODIFIED TRANSLATION ###' +'\n')
            #         modifiedTranslations.append(item.attrib.get("name")+'     ### \? MODIFIED TRANSLATION ###' +'\n')
            #         item.text = item.text.replace("\\?", "?")

        report_file_object.write("****  EMPTY SEGMENTS ****\n\n")
        for item in missingTranslations:
            report_file_object.write(item)

        # report_file_object.write("\n\n\n-------  MODIFIED TRANSLATIONS  -------\n\n")
        # for item in modifiedTranslations:
        #     report_file_object.write(item)

        # xml_tree.write(stringsFile)
