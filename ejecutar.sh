#!/bin/sh
cd "$(dirname "$0")" || exit 1
sh compilar.sh && java -cp out ec.udla.triage.Main
