#!/bin/bash

# Script to kill any process running on port 8080
#
# This script finds and terminates any process that's listening on port 8080.
# Useful when you need to restart an agent or free up the port for development.

PORT=8080

echo "Checking for processes on port $PORT..."

# Find PIDs listening on the port
PIDS=$(lsof -ti:$PORT)

if [ -z "$PIDS" ]; then
    echo "✓ No process found listening on port $PORT"
    exit 0
fi

# Show what we're about to kill
echo "Found process(es) on port $PORT:"
lsof -i:$PORT

# Kill the processes
echo ""
echo "Killing process(es)..."
echo "$PIDS" | xargs -r kill -9

# Verify the port is now free
sleep 1

if lsof -i:$PORT > /dev/null 2>&1; then
    echo "✗ Failed to free port $PORT"
    exit 1
else
    echo "✓ Port $PORT is now free"
    exit 0
fi

