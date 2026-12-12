##################################################################################################################
# Python script to perform CRUD (Create, Read, Update and Delete) Operations on String files
# ----------------------------------------------------------------------------------------------------------------
# Usage: python3 xmlparser.py STRINGS_FILE_NAME FILE_TYPE u KEY VALUE1 VALUE2 
# Arguments:
#   FILE_PATH (String): Full path including name of the Strings file that could be worked on
#   FILE_NAME (String): strings_10.xml or strings_plural_10.xml
#   CRUD OPERATION (String - Single character): i - insert; u - update; r - remove; x - insert or update; Any other is UNSUPPORTED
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

#### Functional components imported here
# System import to access Command Line Arguments
from operator import truediv
import sys
# xml ElementTree for XML Parsing without loading the DOM
import xml.etree.ElementTree as ET
# Since ElementTree lacks Pretty printing, minidom is imported
import xml.dom.minidom as minidom
from xml.dom.minidom import parseString

# CLI Arguments
args_map = {'FilePath':None,
'FileName':None,
'Operation':None,
'Key':None,
'ValueOne':None,
'ValueOther':None}

fileNameStrings = 'strings_10.xml'

##
# Function to Write XML doc to Strings(Singular/Plurals) file
##
def write2OutputStringsFile(root):
    # Get string from xmlTree Root
    xml_string = ET.tostring(root,
    xml_declaration=True,
    encoding='UTF-8')
    
    # Pretty print xml_string using minidom
    dom = minidom.parseString(xml_string) # or xml.dom.minidom.parseString(xml_string)
    pretty_xml_as_string = dom.toprettyxml()
    reparsed = parseString(pretty_xml_as_string)
    reparsed = '\n'.join([line for line in reparsed.toprettyxml(indent=' '*2).split('\n') if line.strip()])
    # print(reparsed)

    # Write back to Strings file, the pretty printed strings
    f = open(args_map['FilePath'], 'w')
    f.write(reparsed)
    f.close()

##
# Function to Add Segment from Arguments to Strings(Singular/Plurals) file
##
def addNodeFromArguments():
    # create element tree object
    tree = ET.parse(args_map['FilePath'])
  
    # get root element
    root = tree.getroot()

    # File name == strings_10.xml otherwise its Plural (strings_plural_10.xml)
    if args_map['FileName'] == fileNameStrings:
        string_segment = ET.SubElement(root, "string", {'name':args_map['Key']})
        string_segment.text = args_map['ValueOne']
        # string_segment.tail = '\n'
    else:
        string_segment = ET.SubElement(root, "plurals", {'name':args_map['Key']})

        # One sub-segment
        sub_segment = ET.SubElement(string_segment, "item", {'quantity':'one'})
        sub_segment.text = args_map['ValueOne']
        # sub_segment.tail = '\n'

        # Other sub-segment
        sub_segment = ET.SubElement(string_segment, "item", {'quantity':'other'})
        sub_segment.text = args_map['ValueOther']
        # sub_segment.tail = '\n'

        # string_segment.tail = '\n'

    # Write xml document to strings file
    write2OutputStringsFile(root)

##
# Function to Update Segment from Arguments to Strings(Singular/Plurals) file
##
def updateNodeFromArguments():
    # create element tree object
    tree = ET.parse(args_map['FilePath'])
  
    # get root element
    root = tree.getroot()

    # File name == strings_10.xml otherwise its Plural (strings_plural_10.xml)
    if args_map['FileName'] == fileNameStrings:
        for string_element in root.findall('string'):
            if string_element.get('name') == args_map['Key']:
                string_element.text = args_map['ValueOne']
                break
    else:
        for string_element in root.findall('plurals'):
            if string_element.get('name') == args_map['Key']:
                for sub_element in string_element.findall('item'):
                    if sub_element.get('quantity') == 'one' and args_map['ValueOne'] is not None:
                        sub_element.text = args_map['ValueOne']
                    elif sub_element.get('quantity') == 'other' and args_map['ValueOther'] is not None:
                        sub_element.text = args_map['ValueOther']
                break

    # Write xml document to strings file
    write2OutputStringsFile(root)

##
# Function to Remove Segment from Arguments to Strings(Singular/Plurals) file
##
def removeNodeFromArguments():
    # create element tree object
    tree = ET.parse(args_map['FilePath'])
  
    # get root element
    root = tree.getroot()

    # File name == strings_10.xml otherwise its Plural (strings_plural_10.xml)
    if args_map['FileName'] == fileNameStrings:
        key_list = [key.strip() for key in args_map['Key'].split(",")]
        for key in key_list:
            for string_element in root.findall('string'):
                if string_element.get('name') == key:
                    root.remove(string_element)
                    break
    else:
        key_list = [key.strip() for key in args_map['Key'].split(",")]
        for key in key_list:
            for string_element in root.findall('plurals'):
                if string_element.get('name') == key:
                    root.remove(string_element)
                    break

    # Write xml document to strings file
    write2OutputStringsFile(root)

##
# Function to Insert/Update Segment from Arguments to Strings(Singular/Plurals) file
# Helper function to perform Up(date)In(sert) on the key of the Segment provided
##
def upsertNodeFromArguments():
    # create element tree object
    tree = ET.parse(args_map['FilePath'])
  
    # get root element
    root = tree.getroot()

    # Boolean to mention whether the key exists or not
    found = False

    # File name == strings_10.xml otherwise its Plural (strings_plural_10.xml)
    if args_map['FileName'] == fileNameStrings:
        for string_element in root.findall('string'):
            if string_element.get('name') == args_map['Key']:
                string_element.text = args_map['ValueOne']
                found = True
                break
    else:
        for string_element in root.findall('plurals'):
            if string_element.get('name') == args_map['Key']:
                for sub_element in string_element.findall('item'):
                    if sub_element.get('quantity') == 'one' and args_map['ValueOne'] is not None:
                        sub_element.text = args_map['ValueOne']
                    elif sub_element.get('quantity') == 'other' and args_map['ValueOther'] is not None:
                        sub_element.text = args_map['ValueOther']
                found = True    
                break
    
    if False == found:
        addNodeFromArguments()
    else:
        # Write xml document to strings file
        write2OutputStringsFile(root)

# Unsupported 
def invalidOperation():
    print('UNSUPPORTED OPERATION')

# map the CRUD Operation argument to the respective function blocks
options = {'i' : addNodeFromArguments,
'u' : updateNodeFromArguments,
'r' : removeNodeFromArguments,
'x' : upsertNodeFromArguments
}

# Main function body
def main():
    # Iterate Arguments and setup args Dictionary
    argc = len(sys.argv)
    for index, key in enumerate(args_map):
        if index<(argc-1):
            args_map[key] = sys.argv[index+1]

    options.get(args_map['Operation'], invalidOperation)()
    return 0

if __name__ == "__main__":
  
    # calling main function
    main()