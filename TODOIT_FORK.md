# toDoit fork

A copy of `flutter_local_notifications` used by the toDoit app. It carries one change on top of an upstream release.

## The change

`AndroidNotificationDetails.fullScreenIntentClass` — the activity that the full-screen intent opens. Upstream always opens the app's launch activity. Opening a dedicated activity from there is a background activity launch, which Android 17 (seen on a Galaxy S26) blocks while the device is locked.

When the value is null, or the activity is not in the manifest, the behaviour is the same as upstream.

Every changed place is marked with a `todoit fork` comment: `git grep -n "todoit fork"`.

## Branches

One branch per upstream release, cut from the upstream tag: `todoit-<version>` (for example `todoit-22.3.3` from `flutter_local_notifications-v22.3.3`). The app pins a commit of that branch. `master` only follows upstream.

## Moving to a new upstream release

1. `git fetch upstream --tags`
2. `git checkout -b todoit-<new> flutter_local_notifications-v<new>`
3. `git cherry-pick flutter_local_notifications-v<old>..todoit-<old>` (every fork commit of the previous branch)
4. Run the tests below, push the branch, and pin its commit in the app.

Drop the fork when upstream can choose the full-screen intent activity (see upstream PRs #1942 and #2674).

## Tests

- Dart: `cd flutter_local_notifications && flutter test`
- Android: `cd flutter_local_notifications/example && flutter build apk --debug --config-only && cd android && ./gradlew :flutter_local_notifications:testDebugUnitTest`
