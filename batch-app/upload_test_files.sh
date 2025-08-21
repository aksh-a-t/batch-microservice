#!/bin/bash

# Configuration
API_BASE_URL="http://batch-app-01-env.eba-hzazfbwj.us-east-1.elasticbeanstalk.com"
FILE_TYPE="Company"
NUM_USERS=25
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Test files to upload (absolute paths)
TEST_FILES=(
    "/Users/aksgupt/app/batch_file_1.txt"
    "/Users/aksgupt/app/batch_file_2.txt"
    "/Users/aksgupt/app/batch_file_3.txt"
)

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to log messages
log() {
    echo -e "${BLUE}[$(date '+%Y-%m-%d %H:%M:%S')]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

# Function to check if file exists
check_file() {
    local file_path="$1"
    if [[ ! -f "$file_path" ]]; then
        log_error "File not found: $file_path"
        return 1
    fi
    return 0
}

# Function to upload a single file
upload_file() {
    local user="$1"
    local file_path="$2"
    local file_name=$(basename "$file_path")
    
    log "Uploading $file_name for user: $user"
    
    local response=$(curl -s -w "\n%{http_code}" \
        --location "${API_BASE_URL}/upload?fileType=${FILE_TYPE}&user=${user}" \
        --form "file=@\"${file_path}\"")
    
    local http_code=$(echo "$response" | tail -n1)
    local response_body=$(echo "$response" | head -n -1)
    
    if [[ "$http_code" -eq 200 ]]; then
        log_success "✓ $file_name uploaded successfully for user: $user"
        return 0
    else
        log_error "✗ Failed to upload $file_name for user: $user (HTTP: $http_code)"
        if [[ -n "$response_body" ]]; then
            echo "   Response: $response_body"
        fi
        return 1
    fi
}

# Function to test API connectivity
test_api_connectivity() {
    log "Testing API connectivity..."
    local response=$(curl -s -w "%{http_code}" -o /dev/null "${API_BASE_URL}/actuator/health" 2>/dev/null || echo "000")
    
    if [[ "$response" -eq 200 ]]; then
        log_success "API is accessible"
        return 0
    else
        log_warning "API health check failed (HTTP: $response). Proceeding anyway..."
        return 1
    fi
}

# Main execution
main() {
    log "Starting batch file upload script"
    log "Configuration:"
    log "  - API URL: $API_BASE_URL"
    log "  - File Type: $FILE_TYPE"
    log "  - Number of Users: $NUM_USERS"
    log "  - Files per User: ${#TEST_FILES[@]}"
    
    # Test API connectivity
    test_api_connectivity
    
    # Verify all test files exist
    log "Verifying test files..."
    for file in "${TEST_FILES[@]}"; do
        if ! check_file "$file"; then
            log_error "Aborting due to missing file: $file"
            exit 1
        fi
        log_success "✓ Found: $file"
    done
    
    # Statistics
    local total_uploads=$((NUM_USERS * ${#TEST_FILES[@]}))
    local successful_uploads=0
    local failed_uploads=0
    
    log "Starting uploads..."
    log "Total uploads to perform: $total_uploads"
    echo
    
    # Upload files for each user
    for ((user_num=1; user_num<=NUM_USERS; user_num++)); do
        local username="user${user_num}"
        log "Processing uploads for $username..."
        
        for file in "${TEST_FILES[@]}"; do
            if upload_file "$username" "$file"; then
                ((successful_uploads++))
            else
                ((failed_uploads++))
            fi
            
            # Small delay to avoid overwhelming the server
            sleep 0.1
        done
        
        # Progress update
        local completed=$((user_num * ${#TEST_FILES[@]}))
        local progress=$((completed * 100 / total_uploads))
        log "Progress: $completed/$total_uploads uploads completed ($progress%)"
        echo
    done
    
    # Final summary
    echo "=================================================="
    log "Upload Summary:"
    log_success "Successful uploads: $successful_uploads"
    if [[ $failed_uploads -gt 0 ]]; then
        log_error "Failed uploads: $failed_uploads"
    else
        log_success "Failed uploads: $failed_uploads"
    fi
    log "Total uploads attempted: $total_uploads"
    
    if [[ $failed_uploads -eq 0 ]]; then
        log_success "🎉 All uploads completed successfully!"
        exit 0
    else
        log_warning "⚠️  Some uploads failed. Check the logs above for details."
        exit 1
    fi
}

# Handle script interruption
trap 'log_error "Script interrupted by user"; exit 130' INT TERM

# Run main function
main "$@"
