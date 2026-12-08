# Mobile API integration handoff

## UI work prepared
- Bottom navigation now uses Home, Featured, and Profile.
- Home's Latest Articles list is ordered by `createdAt` descending using the current local Room repository.
- Featured has a dedicated screen and an explicit empty state. It intentionally does not present every article as featured.
- Public registration has been removed from the welcome flow. The app presents Login only.
- Profile picture selection uses Android's document picker and persists the selected URI locally. The default profile image remains the fallback.
- About and Contact screens mirror the content and tone of the supplied website screenshots.

## Backend contracts still required
The following API details were not present in the supplied mobile project, so no endpoint or payload has been invented:
1. Featured articles endpoint, response model, pagination, and the field that marks an article as featured.
2. Latest articles endpoint and sort/pagination contract.
3. Profile update endpoint and accepted name fields.
4. Profile-image upload endpoint, multipart field name, accepted formats/size limits, and response containing `avatar.original` / `avatar.thumbnail`.
5. Contact-message submission endpoint and request/response model.

## Integration notes
- Current Home data still comes from `ArticleRepository.getAllArticles()` (Room). Replace this source with the API repository when the web/API team publishes its contract.
- Featured is deliberately waiting for its endpoint.
- Profile photo selection currently changes the local app profile and is not uploaded to the server yet. After upload succeeds, call `AuthStorage.setUserAvatarInfo(AvatarBaseResponse(original, thumbnail))` and use the returned URL for Coil rendering.
- The Contact form validates required fields locally. Its Send Message action is a clear API integration point and does not pretend to send a message before an endpoint exists.
- Login remains backed by the existing API authentication flow. Registration API code may remain in the project for backend/admin use, but there is no public registration screen or navigation path in the mobile UI.
