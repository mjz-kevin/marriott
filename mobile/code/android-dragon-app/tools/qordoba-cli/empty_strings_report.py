import importlib
from logging import root
from os import path
from os import makedirs
import shutil
import string
from tokenize import String
from xml.etree import ElementTree as et

# Generates the Report for Empty strings
def generateReport(xmlFile, destReportFile: str):
    with open(destReportFile, "w") as report_file_object:
        report_file_object.write("****  EMPTY SEGMENTS ****\n\n")

        xml_tree = et.parse(xmlFile)
        root = xml_tree.getroot()
        for item in root.findall('string'):
            itemText = item.text
            if not item.attrib.get('name').startswith('APPDOME') and (not itemText or itemText.isspace()):          
                report_file_object.write(item.attrib.get("name")+'\n')
            elif destReportFile.endswith('es-es.txt') and item.attrib.get('name').startswith('COMMUNICATION_PREFERENCES_LANGUAGE_ADA'):
                print('found')

# Main method that traverses all the languages and generate the missing strings report
def main_method():
    rootdir = '.'
    supportedLangs = ['en', 'de', 'es', 'fr', 'ja', 'ko-rKR', 'zh']
    langDirs = ['en-us', 'de-de', 'es-es', 'fr-fr', 'ja-jp', 'ko-kr', 'zh-chs']

    # App Resource Folder
    appResFolder = path.abspath(path.join(rootdir, "../../app/src/main/res"))

    #### Create Reports directory at root as /reports
    reportsDir = rootdir + '/reports'
    # Create folder if doesn't exist otherwise remove
    if path.exists(reportsDir):
        shutil.rmtree(reportsDir)
    makedirs(reportsDir)


    index = 0
    # Traverse Language files from App and copy to current directory
    for lang in supportedLangs:
        valuesFolder = appResFolder+'/values'

        # App/Res/Values folder for languages has a suffix of -lang except English ie /values-de for German
        if lang != 'en':
            valuesFolder = valuesFolder + '-' + lang

        # Pick StringsFile at valuesFolder
        stringsFile = valuesFolder + '/' + 'strings_10.xml'

        # Create Report directory at root as /reports/missingTranslationReport-de-de.txt for German
        reportsFile = reportsDir + '/missingTranslationReport-' + langDirs[index] + '.txt'

        # Invoke Generate report on stringsFile and place at reportsFile
        generateReport(stringsFile, reportsFile)

        index = index + 1

main_method()
