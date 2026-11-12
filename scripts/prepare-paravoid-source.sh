#!/usr/bin/env bash
# Extracts the Paravoid revision pinned in paravoid.rev into .paravoid-source/<revision> (ignored),
# from the paravoid-android repository at PARAVOID_REPOSITORY (default: the sibling checkout).
# Only the committed revision is used, whatever that checkout has checked out or modified.
# Prints the prepared directory.
set -euo pipefail
ROOT=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
REPOSITORY="${PARAVOID_REPOSITORY:-$ROOT/../paravoid-android}"
REV=$(tr -d "[:space:]" < "$ROOT/paravoid.rev")
[[ "$REV" =~ ^[0-9a-f]{40}$ ]] || { echo "paravoid.rev must hold a full commit hash" >&2; exit 1; }
DEST="$ROOT/.paravoid-source/$REV"
if [[ ! -f "$DEST/.prepared" ]]; then
    git -C "$REPOSITORY" cat-file -e "$REV^{commit}" 2>/dev/null || {
        echo "Paravoid revision $REV is not in $REPOSITORY; fetch it there or set PARAVOID_REPOSITORY." >&2
        exit 1
    }
    rm -rf "$DEST.partial"
    mkdir -p "$DEST.partial"
    git -C "$REPOSITORY" archive "$REV" | tar -x -C "$DEST.partial"
    touch "$DEST.partial/.prepared"
    rm -rf "$DEST"
    mv "$DEST.partial" "$DEST"
fi
echo "$DEST"

