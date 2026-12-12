# This script is supposed to fix SSLError by assigning Netskope certificates to a list of tools.
# You can find this list under the main
# How to run:
<#
1. Open Start.
2. Search for PowerShell, right-click the top result, and select the Run as administrator option.
3. Type the following command to allow scripts to run and press Enter:
Set-ExecutionPolicy Unrestricted
4. Type A and press Enter (if applicable).
5. Type the correct path to the script in the following command and run it:
& "C:\PATH\TO\SCRIPT\first_script.ps1"
#>

# configures python-related tools
function configure_python{
    if($Env:REQUESTS_CA_BUNDLE -ne "${bundle}") {
        Write-Host "REQUESTS_CA_BUNDLE" -NoNewline
        setx REQUESTS_CA_BUNDLE "${bundle}"
    }
}

# OpenSSL CLI
function configure_openssl{
    if($Env:SSL_CERT_FILE -ne "${bundle}") {
        Write-Host "SSL_CERT_FILE" -NoNewline
        setx SSL_CERT_FILE "${bundle}"
    }
}

# Curl CLI
function configure_curl{
    if($Env:CURL_CA_BUNDLE -ne "${bundle}") {
        Write-Host "CURL_CA_BUNDLE" -NoNewline
        setx CURL_CA_BUNDLE "${bundle}"
    }
}

# Node.JS
function configure_node_js{
    if($Env:NODE_EXTRA_CA_CERTS -ne "${bundle}") {
        Write-Host "NODE_EXTRA_CA_CERTS" -NoNewline
        setx NODE_EXTRA_CA_CERTS "${bundle}"
    }
}

# Git CLI
function configure_git{
    if($Env:GIT_SSL_CAPATH -ne "${bundle}") {
        Write-Host "GIT_SSL_CAPATH" -NoNewline

        setx GIT_SSL_CAPATH "${bundle}"
    }
}

# Azure CLI
function configure_az{
    # python-based
    configure_python
}

# AWS CLI
function configure_aws{
    if($Env:AWS_CA_BUNDLE -ne "${bundle}") {
        Write-Host "AWS_CA_BUNDLE" -NoNewline
        setx AWS_CA_BUNDLE "${bundle}"
    }
}


function configure_gcloud{
    gcloud config set core/custom_ca_certs_file "$bundle"
}

# Eclipse
# function configure_java{
#     # get java version to specify the PATH
#     $java_version = /usr/libexec/java_home -v 1.8
#     # add cert to java keystore
#     &"C:\Program Files\Java\jdk-$java_version\bin>/keytool \
#     -import -alias netskope-cert-bundle \
#     -storepass changeit \
#     -file $bundle -noprompt
#     "
# }

function configure_composer{
    composer config --global cafile "$bundle"
}

function configure_nmp{
    npm config set cafile "$bundle"
}

# function configure_Android_Studio{
#     bash -c "
#     # Add cert to Android keystore for Android Studio
#     /Applications/Android\ Studio.app/Contents/jre/Contents/Home/bin/keytool \
#     -import -alias netskope-cert-bundle -keystore \
#     /Applications/Android\ Studio.app/Contents/jre/Contents/Home/lib/security/cacerts -storepass changeit \
#     -file $bundle -noprompt
#     "
# }



function tool_exists{
    Param ($command)
    $oldPreference = $ErrorActionPreference
    $ErrorActionPreference = 'stop'
    try {if(Get-Command $command){RETURN $true}}
    Catch {RETURN $false}
    Finally {$ErrorActionPreference=$oldPreference}
}

function generate_bundle{
    ((Get-ChildItem Cert: -Recurse | Where-Object { $_.RawData -ne $null } `
 | Sort-Object -Property Thumbprint -Unique `
 |% { "-----BEGIN CERTIFICATE-----", [System.Convert]::ToBase64String($_.RawData, "InsertLineBreaks"), "-----END CERTIFICATE-----", "" }) `
 -replace "`r","") -join "`n" `
 | Out-File -Encoding ascii "$bundle" -NoNewline
}

#################### MAIN ##########################

# first list of supported command line tools
$tools = @(
"aws"
"az"
"curl"
"openssl"
"git"
"python"
# "java" 
"gcloud" 
"composer"
# "nmp"   # stands for aws_cdk
)

# the list of supported apps
$apps=@(
# "Android Studio"
# "Salesforce Apex Dataloader"
# "Node.JS"
)

# Netskope directory
$ns_data_dir="$env:ProgramData\Netskope\STAgent\download"
# path to the bundle
$bundle="$ns_data_dir\netskope-cert-bundle.pem"



# generate cert bundle
if (test-Path "$bundle" )
{
    Write-Host "Certificate bundle already exists"
}
else
{
    generate_bundle
}
Write-Host "Bundle location : $bundle"




# configure command line tools
foreach ($i in $tools)
{
    if (tool_exists $i)
    { 
        # Write-Host "$i : "
        &"configure_$i"
    }
}

# # configure apps
# foreach ($i in $apps)
# {
#     if (app_exists $i)
#     { 
#         Write-Host $1
#         &"configure_$i"
#     }
# }
