#!/bin/bash

set -e

cd "$(dirname "$0")"
cd "$(git rev-parse --show-toplevel 2>/dev/null || pwd)"

echo "🚀 Running all unit tests..."
echo "-------------------------------------------"

mvn clean verify -DskipITs=false -Dspring.profiles.active=test

echo ""
echo "✅ All tests executed successfully."
echo "-------------------------------------------"

REPORT_PATH="target/site/jacoco/index.html"

if [ -f "$REPORT_PATH" ]; then
    echo "JaCoCo coverage report generated at:"
    echo "   $REPORT_PATH"
    echo ""
    echo "You can open it in your browser, e.g.:"
    echo "   open $REPORT_PATH"
else
    echo "Coverage report not found! Make sure JaCoCo plugin is configured in pom.xml."
fi

echo ""
echo "Done."