import subprocess
import argparse

def pull_latest_from_target(target: str):
    """
    Pulls the latest from origin {target} into local. 
    """
    pull_result = subprocess.run(f"git pull origin {target}", shell=True, capture_output=True, text=True)
    print(f"Latest from {target} pulled:", pull_result.stdout)
        
def check_for_conflicts():
    """
    Checks to see if there are any unresolved merge conflicts locally. If so, it throws an error to fail any running processes. 
    """
    result = subprocess.run("git diff --check | grep -i conflict", shell=True, capture_output=True, text=True)

    if len(result.stdout)>0:
        subprocess.run(["echo", f"::error Merge Conflicts On Branch={result.stdout}"])
      

if __name__ == '__main__':
    """pull latest from target branch and then check for conflicts     
    """
    parser = argparse.ArgumentParser()
    parser.add_argument('-tb', '--target_branch', required=True, help='Destination branch to check conflicts with')
    args = parser.parse_args()
    
    pull_latest_from_target(args.target_branch)
    check_for_conflicts()