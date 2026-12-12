##################################################################################################################
# Python script to perform CRUD (Create, Read, Update and Delete) Operations on String files
# ----------------------------------------------------------------------------------------------------------------
# Usage: python3 xmlparser.py STRINGS_FILE_NAME FILE_TYPE u KEY VALUE1 VALUE2 
# Arguments:
#   STRINGS_FILE_NAME (String): Name of the Strings file that could be worked on
#   FILE_TYPE (Int): 1 for Singular file 2 for Plurals file
#   CRUD OPERATION (String - Single character): i - insert; u - update; r - remove; Any other is UNSUPPORTED
#   KEY (String): Key of the String segement
#   VALUE1 (String): Value of the Key for Singular; Or One item of Plurals-quantity
#   VALUE2 (String): Value of the Key only for Other item of Plurals-quantity
# ----------------------------------------------------------------------------------------------------------------
# Example: python3 xmlparser.py strings_plural_10.xml 2 u MYKEY2 myOneValue1
# ----------------------------------------------------------------------------------------------------------------
# Sample XML Structures
# Singular file
#--------------
# <resources>
#   <string name="GENERAL_DISMISS_BUTTON">Dismiss</string>
# </resources>
#
# Plurals file
#--------------
# <resources>
#  <plurals name="POINT_PLURAL">
#    <item quantity="one">%d Point</item>
#    <item quantity="other">%d Points</item>
#  </plurals>
##################################################################################################################

from os import makedirs, path, rmdir
import shutil
import subprocess


PROJECT_RESOURCE_DIR = '../../app/src/main/res'
SMARTLING_CLI = './smartling-cli'
BULK_DOWNLOAD_FOLDER = 'bulkDownload'
SOURCE_LANG= 'en-US'
OTHER_LANG= '{{.Locale}}'
FILENAME_URI= '{{name .FileURI}}'
EXT_FILEURI= '{{ext .FileURI}}'
SPACE = ' '
PATH_SEPARATOR = '/'
S_FILE_BASENAME = 'strings_10.xml'

SRC_FOLDER_KEY = 'srcFolder'
DST_FOLDER_KEY = 'dstFolder'
RSC_MAP = [{SRC_FOLDER_KEY:'values', DST_FOLDER_KEY:'en-US'},
{SRC_FOLDER_KEY:'values-es', DST_FOLDER_KEY:'es-ES'},
{SRC_FOLDER_KEY:'values-fr', DST_FOLDER_KEY:'fr-FR'},
{SRC_FOLDER_KEY:'values-de', DST_FOLDER_KEY:'de-DE'},
{SRC_FOLDER_KEY:'values-zh', DST_FOLDER_KEY:'zh-ZH'},
{SRC_FOLDER_KEY:'values-ja', DST_FOLDER_KEY:'ja-JA'},
{SRC_FOLDER_KEY:'values-ko-rKR', DST_FOLDER_KEY:'ko-KR'}]


def uploadEnglishFiles():
    seedPath = './tmp'
    if path.exists(seedPath):
        shutil.rmtree(seedPath)

    ENG_S_FILE = PROJECT_RESOURCE_DIR + PATH_SEPARATOR + RSC_MAP[0].get(SRC_FOLDER_KEY) + PATH_SEPARATOR + S_FILE_BASENAME
    ENG_S_DST_FOLDER = seedPath + PATH_SEPARATOR + 'en-US'
    makedirs(ENG_S_DST_FOLDER)
    shutil.copy(ENG_S_FILE, ENG_S_DST_FOLDER)

    ENG_S_RSC_FILE = ENG_S_DST_FOLDER + PATH_SEPARATOR + S_FILE_BASENAME
    command = [SMARTLING_CLI, 'files', 'push', '-d', '.', ENG_S_RSC_FILE, S_FILE_BASENAME, '--type', 'android', '--directive', 'entity_escaping=false']
    # command = [SMARTLING_CLI, 'files', 'push', '-d', '.', ENG_S_RSC_FILE, S_FILE_BASENAME, '--type', 'android']

    subprocess.run(command)

    # Cleanup
    shutil.rmtree(seedPath)
    return 0

def downloadTranslations():
    command = [SMARTLING_CLI, 'files', 'pull', '--format', BULK_DOWNLOAD_FOLDER + PATH_SEPARATOR + OTHER_LANG + PATH_SEPARATOR + FILENAME_URI + EXT_FILEURI, '--retrieve=published']
    subprocess.run(command)

    command = [SMARTLING_CLI, 'files', 'pull', '--source', '--format', BULK_DOWNLOAD_FOLDER + PATH_SEPARATOR + SOURCE_LANG + PATH_SEPARATOR + FILENAME_URI + EXT_FILEURI, '--retrieve=published']
    subprocess.run(command)

    return 0

def uploadPluralStrings():
    return 0

def createInitialSeed():
    # Remove Seed folder if exists
    seedPath = './seed'
    if path.exists(seedPath):
        shutil.rmtree(seedPath)
 
    for entity in RSC_MAP:
        srcFolder = PROJECT_RESOURCE_DIR + PATH_SEPARATOR + entity[SRC_FOLDER_KEY]
        destFolder = seedPath + PATH_SEPARATOR + entity[DST_FOLDER_KEY]

        # Make Destination Language File
        makedirs(destFolder)

        # Copying Singular File
        srcFile = srcFolder + PATH_SEPARATOR + 'strings_10.xml'
        shutil.copy(srcFile, destFolder + PATH_SEPARATOR)

        # Copying Plural File
        srcFile = srcFolder + PATH_SEPARATOR + 'strings_plural_10.xml'
        shutil.copy(srcFile, destFolder + PATH_SEPARATOR)

    return 0

# Main function body
def main():
    # Iterate Arguments and setup args Dictionary
    # uploadEnglishFiles()
    downloadTranslations()
    # uploadPluralStrings()
    # createInitialSeed()
    return 0

if __name__ == "__main__":
  
    # calling main function
    main()