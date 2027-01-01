# CODEBASE.md: yt-custom-morphe-patches Semantic Digest

> **Notice**: AI-optimized semantic index. Do not write narrative prose. Keep token density high.

## 1. System Topology & Data Flow
```text
Entrypoint ──> CLI/Parser ──> Domain Logic ──> Infra/IO
```

## 2. Global Constraints & Architecture Patterns
- **Primary Language**: Kotlin / Android (Gradle)
- **Architectural Paradigm**: Role-based (domain/, infra/, api/cli/, tui/)
- **Hard Constraints**: <400 lines/file, <60 lines/fn, zero production unwrap(), 0 warnings.
- **Target Distribution**: Linux x86_64 standalone binary

## 3. Module & Interface Skeleton

### `.github/scripts/issue-triage/triage.js` (Role: general, Lines: 331)
- **Responsibility**: Core general logic in .github/scripts/issue-triage/triage.js
- **Public Functions & Signatures**:
  ```js
  async function requestDecision(
  async function askModels(
  function parseModels(value)
  function closeComment(missing)
  function escapeHtml(text)
  async function writeSummary(core, heading, lines)
  async function isMaintainer(
  async function findTask(
  async function run(
  ```

### `.github/scripts/issue-triage/triage_prompt.js` (Role: general, Lines: 145)
- **Responsibility**: Core general logic in .github/scripts/issue-triage/triage_prompt.js
- **Public Functions & Signatures**:
  ```js
  function parseForm(body)
  function hasEvidence(text)
  function truncate(text, maxChars)
  function buildMessages(
  function parseDecision(content)
  function validateTitle(title, type)
  ```

### `build.gradle.kts` (Role: tui, Lines: 1)
- **Responsibility**: Core tui logic in build.gradle.kts

### `extensions/extension/build.gradle.kts` (Role: tui, Lines: 7)
- **Responsibility**: Core tui logic in extensions/extension/build.gradle.kts

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/discord/DiscordNetworkTrim.java` (Role: general, Lines: 49)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/discord/DiscordNetworkTrim.java
- **Imports**: import app.paisen.ytfilter.extension.shared.UrlFilterUtils
- **Types & Enums**:
  ```java
  public final class DiscordNetworkTrim
  ```
- **Public Functions & Signatures**:
  ```java
  public static String filterUrl(String url)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ElementCommandExtractor.java` (Role: general, Lines: 252)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ElementCommandExtractor.java
- **Imports**: import android.util.Base64, import java.util.List, import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem
- **Types & Enums**:
  ```java
  final class ElementCommandExtractor
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ElementExtractor.java` (Role: general, Lines: 336)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ElementExtractor.java
- **Imports**: import java.util.ArrayList, import java.util.Collections, import java.util.LinkedHashMap, import java.util.List, import java.util.Locale, import java.util.Map
- **Types & Enums**:
  ```java
  public final class ElementExtractor
  public static final class CachedChannel
  static final class ExtractedItem
  ```
- **Public Functions & Signatures**:
  ```java
  public static List<CachedChannel> getRecentlySeenChannels(int limit)
  public static CachedChannel getCachedChannel(String channelId)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ElementVideoExtractor.java` (Role: general, Lines: 162)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ElementVideoExtractor.java
- **Imports**: import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem
- **Types & Enums**:
  ```java
  final class ElementVideoExtractor
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/FeedFilterEngine.java` (Role: general, Lines: 313)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/FeedFilterEngine.java
- **Imports**: import android.content.Context, import android.util.Log, import java.util.List, import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem, import app.paisen.ytfilter.extension.storage.FilterRuleStore, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot
- **Types & Enums**:
  ```java
  public final class FeedFilterEngine
  ```
- **Public Functions & Signatures**:
  ```java
  public static boolean onLithoFilter(
  public static byte[] onElementLoaded(byte[] bytes)
  public static byte[] filterShortsSequence(Object originalMessageLite, byte[] morpheBytes)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/MorpheBridge.java` (Role: general, Lines: 238)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/MorpheBridge.java
- **Imports**: import android.app.Application, import android.content.Context, import java.lang.reflect.Field, import java.lang.reflect.Method
- **Types & Enums**:
  ```java
  public final class MorpheBridge
  ```
- **Public Functions & Signatures**:
  ```java
  public static Context getAppContext()
  public static String getIdentifier(Object contextInterface)
  public static StringBuilder getPathBuilder(Object contextInterface)
  public static byte[] getElementBytes(Object element)
  public static boolean isPlayerMaximizedOrFullscreen()
  public static String getCurrentChannelBrowseId()
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ProtoReader.java` (Role: general, Lines: 237)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/ProtoReader.java
- **Imports**: import java.io.ByteArrayOutputStream, import java.nio.charset.StandardCharsets
- **Types & Enums**:
  ```java
  public final class ProtoReader
  public interface FieldVisitor
  public interface EntryDropPredicate
  ```
- **Public Functions & Signatures**:
  ```java
  public static void visit(byte[] bytes, int start, int end, FieldVisitor visitor)
  public static String readString(byte[] bytes, int start, int end)
  public static void visitPath(
  public static byte[] dropTopLevelFields(byte[] bytes, EntryDropPredicate predicate)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/RuleMatcher.java` (Role: general, Lines: 149)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/filter/RuleMatcher.java
- **Imports**: import android.util.Log, import java.util.Locale, import app.paisen.ytfilter.extension.filter.ElementExtractor.CachedChannel, import app.paisen.ytfilter.extension.filter.ElementExtractor.ExtractedItem, import app.paisen.ytfilter.extension.storage.FilterRules.CompiledKeyword, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot
- **Types & Enums**:
  ```java
  final class RuleMatcher
  private interface StringConsumer
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/flyout/FlyoutIconHelper.java` (Role: general, Lines: 112)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/flyout/FlyoutIconHelper.java
- **Imports**: import android.content.Context, import android.content.res.ColorStateList, import android.graphics.drawable.Drawable, import android.view.View, import android.view.ViewGroup, import android.widget.ImageView, import android.widget.TextView, import java.lang.reflect.Method
- **Types & Enums**:
  ```java
  final class FlyoutIconHelper
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/flyout/MorpheFlyoutBridge.java` (Role: general, Lines: 341)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/flyout/MorpheFlyoutBridge.java
- **Imports**: import android.app.Activity, import android.content.Context, import android.graphics.drawable.Drawable, import android.util.Pair, import android.view.View, import android.widget.TextView, import android.widget.Toast, import java.lang.reflect.Constructor, import java.lang.reflect.Method, import java.util.concurrent.Future, import java.util.function.Predicate
- **Types & Enums**:
  ```java
  final class MorpheFlyoutBridge
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/flyout/QuickBlockMenuHandler.java` (Role: tui, Lines: 359)
- **Responsibility**: Core tui logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/flyout/QuickBlockMenuHandler.java
- **Imports**: import android.app.Dialog, import android.content.Context, import android.graphics.drawable.Drawable, import android.util.Log, import android.util.Pair, import android.view.View, import android.view.ViewGroup, import android.widget.TextView, import org.json.JSONObject, import java.io.ByteArrayOutputStream, import java.io.InputStream, import java.io.OutputStream, import java.net.HttpURLConnection, import java.net.URL, import java.nio.charset.StandardCharsets, import java.util.Locale, import java.util.concurrent.ExecutorService, import java.util.concurrent.Executors, import java.util.concurrent.Future, import app.paisen.ytfilter.extension.filter.ElementExtractor, import app.paisen.ytfilter.extension.filter.ElementExtractor.CachedChannel, import app.paisen.ytfilter.extension.filter.MorpheBridge, import app.paisen.ytfilter.extension.storage.FilterRuleStore, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot
- **Types & Enums**:
  ```java
  public final class QuickBlockMenuHandler
  ```
- **Public Functions & Signatures**:
  ```java
  public static int addVideoOrChannelFlyoutButton(Object flyoutPanel, int nextButtonIndex)
  public static int addShortsFlyoutButton(Object flyoutPanel, int nextButtonIndex)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteAudioEngine.java` (Role: general, Lines: 146)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteAudioEngine.java
- **Imports**: import android.content.Context, import android.content.SharedPreferences, import java.util.ArrayList, import java.util.Collections, import java.util.Comparator, import java.util.List, import app.paisen.ytfilter.extension.filter.MorpheBridge
- **Types & Enums**:
  ```java
  public final class YtmLiteAudioEngine
  ```
- **Public Functions & Signatures**:
  ```java
  public static List<Object> filterAndPrioritizeFormats(List<Object> adaptiveFormats)
  public int compare(Object a, Object b)
  public static boolean resolveBooleanPref(SharedPreferences prefs, String key, boolean current)
  public static String resolveStringPref(SharedPreferences prefs, String key, String current)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteBridge.java` (Role: general, Lines: 149)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteBridge.java
- **Imports**: import java.lang.reflect.Field, import java.lang.reflect.Method
- **Types & Enums**:
  ```java
  public final class YtmLiteBridge
  ```
- **Public Functions & Signatures**:
  ```java
  public static void saveSetting(String fieldName, Object value)
  public static void saveEnumSetting(String fieldName, String enumClassName, String enumConstant)
  public static String getFormatMimeType(Object format)
  public static int getFormatItag(Object format)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteConfig.java` (Role: general, Lines: 133)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteConfig.java
- **Imports**: import android.content.Context, import android.content.SharedPreferences, import android.util.Log, import app.paisen.ytfilter.extension.filter.MorpheBridge
- **Types & Enums**:
  ```java
  public final class YtmLiteConfig
  ```
- **Public Functions & Signatures**:
  ```java
  public static void setConfiguredDownloaderPackage(String pkg)
  public static void applyDefaultsIfNeeded()
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteLithoFilter.java` (Role: general, Lines: 352)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteLithoFilter.java
- **Imports**: import android.util.Log, import java.nio.charset.StandardCharsets, import java.util.ArrayList, import java.util.HashSet, import java.util.List, import java.util.Locale, import java.util.Set, import app.paisen.ytfilter.extension.filter.MorpheBridge, import app.paisen.ytfilter.extension.filter.ProtoReader
- **Types & Enums**:
  ```java
  public final class YtmLiteLithoFilter
  ```
- **Public Functions & Signatures**:
  ```java
  public static boolean onLithoFilter(
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteNetworkTrim.java` (Role: general, Lines: 41)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/music/YtmLiteNetworkTrim.java
- **Types & Enums**:
  ```java
  public final class YtmLiteNetworkTrim
  ```
- **Public Functions & Signatures**:
  ```java
  public static String filterUrl(String url)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/pocketfm/PocketFmNetworkTrim.java` (Role: general, Lines: 69)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/pocketfm/PocketFmNetworkTrim.java
- **Imports**: import app.paisen.ytfilter.extension.shared.UrlFilterUtils
- **Types & Enums**:
  ```java
  public final class PocketFmNetworkTrim
  ```
- **Public Functions & Signatures**:
  ```java
  public static String filterUrl(String url)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/search/ChannelAvatarLoader.java` (Role: general, Lines: 96)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/search/ChannelAvatarLoader.java
- **Imports**: import android.graphics.Bitmap, import android.graphics.BitmapFactory, import android.graphics.BitmapShader, import android.graphics.Canvas, import android.graphics.Paint, import android.graphics.Shader, import android.os.Handler, import android.os.Looper, import android.util.LruCache, import android.widget.ImageView, import java.io.InputStream, import java.net.HttpURLConnection, import java.net.URL, import java.util.concurrent.ExecutorService, import java.util.concurrent.Executors
- **Types & Enums**:
  ```java
  public final class ChannelAvatarLoader
  ```
- **Public Functions & Signatures**:
  ```java
  public static void loadInto(ImageView target, String urlString)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/search/YouTubeChannelSearchClient.java` (Role: general, Lines: 237)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/search/YouTubeChannelSearchClient.java
- **Imports**: import org.json.JSONArray, import org.json.JSONObject, import java.io.ByteArrayOutputStream, import java.io.IOException, import java.io.InputStream, import java.io.OutputStream, import java.net.HttpURLConnection, import java.net.URL, import java.nio.charset.StandardCharsets, import java.util.ArrayList, import java.util.LinkedHashMap, import java.util.List, import java.util.Locale, import java.util.Map
- **Types & Enums**:
  ```java
  public final class YouTubeChannelSearchClient
  public static final class ChannelResult
  ```
- **Public Functions & Signatures**:
  ```java
  public ChannelResult(
  public static List<ChannelResult> searchChannels(String query) throws IOException
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/ChannelPickerDialogs.java` (Role: general, Lines: 382)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/ChannelPickerDialogs.java
- **Imports**: import android.app.Dialog, import android.content.Context, import android.graphics.Typeface, import android.graphics.drawable.GradientDrawable, import android.os.Handler, import android.text.Editable, import android.text.TextWatcher, import android.util.TypedValue, import android.view.Gravity, import android.view.View, import android.view.ViewGroup, import android.view.inputmethod.EditorInfo, import android.widget.EditText, import android.widget.ImageView, import android.widget.LinearLayout, import android.widget.ScrollView, import android.widget.TextView, import android.widget.Toast, import java.util.List, import java.util.Locale, import java.util.concurrent.ExecutorService, import app.paisen.ytfilter.extension.filter.ElementExtractor, import app.paisen.ytfilter.extension.filter.ElementExtractor.CachedChannel, import app.paisen.ytfilter.extension.search.ChannelAvatarLoader, import app.paisen.ytfilter.extension.search.YouTubeChannelSearchClient, import app.paisen.ytfilter.extension.search.YouTubeChannelSearchClient.ChannelResult, import app.paisen.ytfilter.extension.storage.FilterRuleStore, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot
- **Types & Enums**:
  ```java
  final class ChannelPickerDialogs
  ```
- **Public Functions & Signatures**:
  ```java
  public void beforeTextChanged(CharSequence s, int start, int count, int after)
  public void onTextChanged(CharSequence s, int start, int before, int count)
  public void afterTextChanged(Editable s)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterDialogs.java` (Role: general, Lines: 250)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterDialogs.java
- **Imports**: import android.app.Dialog, import android.content.Context, import android.content.res.ColorStateList, import android.view.Gravity, import android.widget.CheckBox, import android.widget.EditText, import android.widget.LinearLayout, import android.widget.TextView, import android.widget.Toast, import app.paisen.ytfilter.extension.storage.FilterRuleStore, import app.paisen.ytfilter.extension.storage.FilterRules, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword
- **Types & Enums**:
  ```java
  final class FilterDialogs
  interface OnRulesChanged
  interface OnImportAction
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterSettingsActivity.java` (Role: general, Lines: 265)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterSettingsActivity.java
- **Imports**: import android.app.Activity, import android.content.Intent, import android.graphics.Typeface, import android.graphics.drawable.Drawable, import android.net.Uri, import android.os.Bundle, import android.os.Handler, import android.os.Looper, import android.util.TypedValue, import android.view.Gravity, import android.view.View, import android.view.ViewGroup, import android.widget.ImageButton, import android.widget.LinearLayout, import android.widget.ScrollView, import android.widget.TextView, import android.widget.Toast, import java.util.concurrent.ExecutorService, import java.util.concurrent.Executors, import app.paisen.ytfilter.extension.storage.FilterRuleStore, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot, import app.paisen.ytfilter.extension.storage.FilterRules.ImportResult, import app.paisen.ytfilter.extension.storage.FilterTransferHelper
- **Types & Enums**:
  ```java
  public class FilterSettingsActivity extends Activity
  ```
- **Public Functions & Signatures**:
  ```java
  public void onRender()
  public void onStartExport()
  public void onStartImport()
  public void onFetchUrl(String url, boolean merge)
  public void onApplyJson(String json, boolean merge)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterSettingsCards.java` (Role: general, Lines: 308)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterSettingsCards.java
- **Imports**: import android.app.Activity, import android.content.ClipData, import android.content.ClipboardManager, import android.content.Context, import android.graphics.Typeface, import android.os.Handler, import android.util.TypedValue, import android.view.Gravity, import android.view.View, import android.view.ViewGroup, import android.widget.LinearLayout, import android.widget.TextView, import android.widget.Toast, import java.util.concurrent.ExecutorService, import app.paisen.ytfilter.extension.storage.FilterRuleStore, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot, import app.paisen.ytfilter.extension.storage.FilterRules.SurfaceConfig
- **Types & Enums**:
  ```java
  final class FilterSettingsCards
  interface Callbacks
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterTheme.java` (Role: general, Lines: 343)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterTheme.java
- **Imports**: import android.app.Activity, import android.app.Dialog, import android.content.Context, import android.content.res.ColorStateList, import android.graphics.Color, import android.graphics.Typeface, import android.graphics.drawable.ColorDrawable, import android.graphics.drawable.Drawable, import android.graphics.drawable.GradientDrawable, import android.os.Build, import android.util.TypedValue, import android.view.Gravity, import android.view.View, import android.view.ViewGroup, import android.view.Window, import android.view.WindowManager, import android.widget.EditText, import android.widget.LinearLayout, import android.widget.Switch, import android.widget.TextView, import java.lang.reflect.Method
- **Types & Enums**:
  ```java
  final class FilterTheme
  interface OnToggleListener
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterThemeColors.java` (Role: general, Lines: 74)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/settings/FilterThemeColors.java
- **Imports**: import android.content.Context, import android.content.res.Configuration, import android.graphics.Color
- **Types & Enums**:
  ```java
  final class FilterThemeColors
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/shared/UrlFilterUtils.java` (Role: general, Lines: 97)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/shared/UrlFilterUtils.java
- **Imports**: import java.util.Locale
- **Types & Enums**:
  ```java
  public final class UrlFilterUtils
  ```
- **Public Functions & Signatures**:
  ```java
  public static String filterHostUrl(String url, String[] blockedHosts)
  public static String filterHostOrApiPathUrl(
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterRuleSerializer.java` (Role: general, Lines: 156)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterRuleSerializer.java
- **Imports**: import org.json.JSONArray, import org.json.JSONException, import org.json.JSONObject, import java.util.ArrayList, import java.util.List, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot, import app.paisen.ytfilter.extension.storage.FilterRules.SurfaceConfig
- **Types & Enums**:
  ```java
  final class FilterRuleSerializer
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterRuleStore.java` (Role: general, Lines: 327)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterRuleStore.java
- **Imports**: import android.content.Context, import org.json.JSONException, import org.json.JSONObject, import java.io.ByteArrayOutputStream, import java.io.File, import java.io.FileInputStream, import java.io.FileOutputStream, import java.nio.charset.StandardCharsets, import java.util.ArrayList, import java.util.LinkedHashMap, import java.util.LinkedHashSet, import java.util.List, import java.util.Map, import java.util.Set, import java.util.regex.Pattern, import java.util.regex.PatternSyntaxException, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedChannel, import app.paisen.ytfilter.extension.storage.FilterRules.BlockedKeyword, import app.paisen.ytfilter.extension.storage.FilterRules.FilterSnapshot, import app.paisen.ytfilter.extension.storage.FilterRules.ImportResult, import app.paisen.ytfilter.extension.storage.FilterRules.SurfaceConfig
- **Types & Enums**:
  ```java
  public final class FilterRuleStore
  ```
- **Public Functions & Signatures**:
  ```java
  public static FilterSnapshot getSnapshot(Context context)
  public static FilterSnapshot updateSurfaces(Context context, SurfaceConfig surfaces)
  public static boolean addChannel(Context context, BlockedChannel channel)
  public static boolean removeChannel(Context context, BlockedChannel channel)
  public static String validateKeywordError(String pattern, boolean isRegex)
  public static boolean addKeyword(Context context, BlockedKeyword keyword)
  public static boolean removeKeyword(Context context, BlockedKeyword keyword)
  public static void addRemoteUrl(Context context, String url)
  public static String exportToJson(Context context)
  public static ImportResult importFromJson(Context context, String rawJson, boolean merge)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterRules.java` (Role: general, Lines: 293)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterRules.java
- **Imports**: import java.util.ArrayList, import java.util.Collections, import java.util.HashSet, import java.util.List, import java.util.Locale, import java.util.Set, import java.util.regex.Pattern, import java.util.regex.PatternSyntaxException
- **Types & Enums**:
  ```java
  public final class FilterRules
  public static final class SurfaceConfig
  public static final class BlockedChannel
  public static final class BlockedKeyword
  public static final class CompiledKeyword
  public static final class FilterSnapshot
  public static final class ImportResult
  ```
- **Public Functions & Signatures**:
  ```java
  public SurfaceConfig(
  public static SurfaceConfig defaults()
  public BlockedChannel(String channelId, String handle, String displayName, long addedAt)
  public String dedupeKey()
  public String primaryLabel()
  public String secondaryLabel()
  public BlockedKeyword(
  public String dedupeKey()
  public boolean matchesText(String text)
  public FilterSnapshot(
  public ImportResult(boolean success, int channelsAdded, int keywordsAdded, String errorMessage)
  public static String clean(String value)
  public static String normalizeHandle(String handle)
  public static BlockedChannel parseChannelInput(String rawInput, String optionalLabel)
  public static boolean isLikelyChannelId(String value)
  ```

### `extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterTransferHelper.java` (Role: general, Lines: 80)
- **Responsibility**: Core general logic in extensions/extension/src/main/java/app/paisen/ytfilter/extension/storage/FilterTransferHelper.java
- **Imports**: import android.content.Context, import android.net.Uri, import java.io.ByteArrayOutputStream, import java.io.IOException, import java.io.InputStream, import java.io.OutputStream, import java.net.HttpURLConnection, import java.net.URL, import java.nio.charset.StandardCharsets
- **Types & Enums**:
  ```java
  public final class FilterTransferHelper
  ```
- **Public Functions & Signatures**:
  ```java
  public static void writeUriText(Context context, Uri uri, String content) throws IOException
  public static String readUriText(Context context, Uri uri) throws IOException
  public static String fetchUrlText(String urlString) throws IOException
  ```

### `extensions/myjio-lite/build.gradle.kts` (Role: tui, Lines: 7)
- **Responsibility**: Core tui logic in extensions/myjio-lite/build.gradle.kts

### `extensions/myjio-lite/src/main/java/app/paisen/myjiolite/extension/MyJioLiteFilter.java` (Role: general, Lines: 96)
- **Responsibility**: Core general logic in extensions/myjio-lite/src/main/java/app/paisen/myjiolite/extension/MyJioLiteFilter.java
- **Imports**: import java.lang.reflect.Method, import java.util.ArrayList, import java.util.List, import java.util.Locale, import java.util.function.Function
- **Types & Enums**:
  ```java
  public final class MyJioLiteFilter
  ```
- **Public Functions & Signatures**:
  ```java
  public static List<?> filterDisplayList(List<?> source)
  public static List<?> hideNewsBriefs(List<?> source)
  ```

### `patches/build.gradle.kts` (Role: tui, Lines: 323)
- **Responsibility**: Core tui logic in patches/build.gradle.kts
- **Imports**: import com.android.tools.r8.CompilationMode, import com.android.tools.r8.D8, import com.android.tools.r8.D8Command, import com.android.tools.r8.OutputMode, import com.android.tools.r8.utils.ArchiveResourceProvider, import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer, import java.net.URI, import java.util.zip.ZipEntry, import java.util.zip.ZipFile, import java.util.zip.ZipOutputStream
- **Public Functions & Signatures**:
  ```kotlin
  fun fetchText(url: String): String
  fun downloadFile(url: String, dest: File)
  fun extractJsonStringField(json: String, field: String): String
  fun readZipEntryBytes(zip: ZipFile, name: String): ByteArray?
  fun writeBytes(name: String, bytes: ByteArray)
  ```

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/amazon/lite/AmazonIndiaLitePatch.kt` (Role: general, Lines: 102)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/amazon/lite/AmazonIndiaLitePatch.kt
- **Imports**: import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.patch.ApkFileType, import app.morphe.patcher.patch.AppTarget, import app.morphe.patcher.patch.Compatibility, import app.morphe.patcher.patch.patch, import app.morphe.patcher.util.smali.ExternalLabel, import app.paisen.ytfilter.patches.shared.findConcreteMatch, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/discord/declutter/DiscordUpsellDeclutterPatch.kt` (Role: general, Lines: 80)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/discord/declutter/DiscordUpsellDeclutterPatch.kt
- **Imports**: import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.patch.patch, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_DISCORD, import app.paisen.ytfilter.patches.shared.findConcreteMatch, import app.paisen.ytfilter.patches.shared.stubVoidMethod, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/discord/lightweight/DiscordTelemetryTrimPatch.kt` (Role: general, Lines: 94)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/discord/lightweight/DiscordTelemetryTrimPatch.kt
- **Imports**: import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.patch.patch, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_DISCORD, import app.paisen.ytfilter.patches.shared.findConcreteMatch, import app.paisen.ytfilter.patches.shared.hookOkHttpUrlFilter, import app.paisen.ytfilter.patches.shared.stubVoidMethod, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/music/audio/YtmLiteAudioOnlyPatch.kt` (Role: general, Lines: 128)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/music/audio/YtmLiteAudioOnlyPatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.getInstruction, import app.morphe.patcher.methodCall, import app.morphe.patcher.patch.patch, import app.morphe.patcher.string, import app.morphe.patcher.util.addInstructionsAtControlFlowLabel, import app.morphe.patcher.util.cloneParameters, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC, import com.android.tools.smali.dexlib2.Opcode, import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/music/declutter/YtmLiteDeclutterPatch.kt` (Role: general, Lines: 55)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/music/declutter/YtmLiteDeclutterPatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.patch.patch, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/music/defaults/YtmLiteDefaultsPatch.kt` (Role: general, Lines: 58)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/music/defaults/YtmLiteDefaultsPatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.patch.patch, import app.morphe.patcher.patch.stringOption, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/music/lightweight/YtmLiteLightweightPatch.kt` (Role: general, Lines: 60)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/music/lightweight/YtmLiteLightweightPatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.methodCall, import app.morphe.patcher.patch.patch, import app.morphe.patcher.util.registersUsed, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC, import com.android.tools.smali.dexlib2.AccessFlags, import com.android.tools.smali.dexlib2.Opcode, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/myjio/lite/MyJioLitePatch.kt` (Role: general, Lines: 76)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/myjio/lite/MyJioLitePatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.patch.ApkFileType, import app.morphe.patcher.patch.AppTarget, import app.morphe.patcher.patch.Compatibility, import app.morphe.patcher.patch.PatchException, import app.morphe.patcher.patch.patch, import app.morphe.patcher.patch.resourceXml, import com.android.tools.smali.dexlib2.Opcode, import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/pocketfm/ad/PocketFmHideAdsPatch.kt` (Role: general, Lines: 94)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/pocketfm/ad/PocketFmHideAdsPatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.patch.patch, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_POCKETFM, import app.paisen.ytfilter.patches.shared.stubBooleanFalseMethod, import app.paisen.ytfilter.patches.shared.stubStringMethod, import app.paisen.ytfilter.patches.shared.stubVoidMethod, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/pocketfm/declutter/PocketFmDeclutterPatch.kt` (Role: general, Lines: 36)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/pocketfm/declutter/PocketFmDeclutterPatch.kt
- **Imports**: import app.morphe.patcher.patch.patch, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_POCKETFM, import app.paisen.ytfilter.patches.shared.stubVoidMethod, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/pocketfm/lightweight/PocketFmLightweightPatch.kt` (Role: general, Lines: 110)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/pocketfm/lightweight/PocketFmLightweightPatch.kt
- **Imports**: import app.morphe.patcher.patch.patch, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_POCKETFM, import app.paisen.ytfilter.patches.shared.hookOkHttpUrlFilter, import app.paisen.ytfilter.patches.shared.stubVoidMethod, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/shared/Constants.kt` (Role: general, Lines: 103)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/shared/Constants.kt
- **Imports**: import app.morphe.patcher.patch.ApkFileType, import app.morphe.patcher.patch.AppTarget, import app.morphe.patcher.patch.Compatibility
- **Types & Enums**:
  ```kotlin
  object Constants
  ```

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/shared/MethodHookUtils.kt` (Role: general, Lines: 115)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/shared/MethodHookUtils.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import java.util.logging.Logger
- **Public Functions & Signatures**:
  ```kotlin
  internal fun findConcreteMatch(
  internal fun stubVoidMethod(
  internal fun stubBooleanFalseMethod(
  internal fun stubStringMethod(
  internal fun hookOkHttpUrlFilter(log: Logger, filterClassDescriptor: String)
  ```

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/youtube/filter/FeedFilterEnginePatch.kt` (Role: general, Lines: 127)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/youtube/filter/FeedFilterEnginePatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.addInstructions, import app.morphe.patcher.extensions.InstructionExtensions.getInstruction, import app.morphe.patcher.methodCall, import app.morphe.patcher.patch.patch, import app.morphe.patcher.util.addInstructionsAtControlFlowLabel, import app.morphe.patcher.util.cloneParameters, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE, import app.paisen.ytfilter.patches.youtube.settings.customFilterSettingsPatch, import com.android.tools.smali.dexlib2.Opcode, import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/youtube/flyout/QuickBlockMenuPatch.kt` (Role: tui, Lines: 67)
- **Responsibility**: Core tui logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/youtube/flyout/QuickBlockMenuPatch.kt
- **Imports**: import app.morphe.patcher.Fingerprint, import app.morphe.patcher.extensions.InstructionExtensions.getInstruction, import app.morphe.patcher.patch.patch, import app.morphe.patcher.util.addInstructionsAtControlFlowLabel, import app.morphe.patcher.util.cloneParameters, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE, import app.paisen.ytfilter.patches.youtube.filter.feedFilterEnginePatch, import com.android.tools.smali.dexlib2.Opcode, import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction, import java.util.logging.Logger

### `patches/src/main/kotlin/app/paisen/ytfilter/patches/youtube/settings/CustomFilterSettingsPatch.kt` (Role: general, Lines: 121)
- **Responsibility**: Core general logic in patches/src/main/kotlin/app/paisen/ytfilter/patches/youtube/settings/CustomFilterSettingsPatch.kt
- **Imports**: import app.morphe.patcher.patch.patch, import app.morphe.patcher.patch.resourceFile, import app.morphe.patcher.patch.resourceXml, import app.morphe.patcher.patch.resourceXmlOrNull, import app.paisen.ytfilter.patches.shared.Constants.COMPATIBILITY_YOUTUBE

### `patches/src/main/kotlin/util/PatchListGenerator.kt` (Role: utils, Lines: 166)
- **Responsibility**: Core utils logic in patches/src/main/kotlin/util/PatchListGenerator.kt
- **Imports**: import app.morphe.patcher.patch.Patch, import app.morphe.patcher.patch.loadPatchesFromJar, import com.google.gson.GsonBuilder, import com.google.gson.JsonObject, import java.io.File, import java.util.jar.JarFile, import kotlin.reflect.KClass, import kotlin.reflect.KType, import kotlin.reflect.KVariance
- **Types & Enums**:
  ```kotlin
  private class JsonPatch(
  class Option(
  private class JsonCompatibility(
  class Target(
  ```
- **Public Functions & Signatures**:
  ```kotlin
  fun main(args: Array<String>)
  ```

### `settings.gradle.kts` (Role: general, Lines: 18)
- **Responsibility**: Core general logic in settings.gradle.kts

### `tests/myjio-lite/MyJioLiteFilterTest.java` (Role: general, Lines: 33)
- **Responsibility**: Core general logic in tests/myjio-lite/MyJioLiteFilterTest.java
- **Imports**: import com.jio.myjio.dashboard.pojo.home.HomeMainContent, import java.util.ArrayList, import java.util.List
- **Types & Enums**:
  ```java
  final class MyJioLiteFilterTest
  ```
- **Public Functions & Signatures**:
  ```java
  public static void main(String[] args)
  ```

### `tests/myjio-lite/fixtures/com/jio/myjio/dashboard/pojo/home/HomeMainContent.java` (Role: general, Lines: 14)
- **Responsibility**: Core general logic in tests/myjio-lite/fixtures/com/jio/myjio/dashboard/pojo/home/HomeMainContent.java
- **Types & Enums**:
  ```java
  public final class HomeMainContent
  ```
- **Public Functions & Signatures**:
  ```java
  public HomeMainContent(String title)
  public String getTitle()
  ```

## 4. Execution Lifecycle Trace
1. **Startup**: Entrypoint parses CLI flags & dispatches command.
2. **Execution**: Core domain logic processes inputs and evaluates rules.
3. **Persistence / I/O**: Domain logic calls infra for disk/terminal I/O.
4. **Exit**: Graceful termination with standard exit codes.

## 5. Build, Test & Lint Gates (Not Runtime Verification)
```bash
./gradlew :app:compileDebugKotlin --no-daemon
./gradlew testDebugUnitTest --no-daemon
./gradlew lint --no-daemon
# Gates only; verify changed behavior by running the app/binary/UI.
```
