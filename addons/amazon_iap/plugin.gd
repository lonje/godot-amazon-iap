@tool
extends EditorPlugin
## Amazon Appstore purchases: adds the singleton AmazonIap and Amazon's
## Appstore SDK to the Gradle build of every Android preset with the feature tag amazon, and to no other.

var _export: AmazonIapExport


func _enter_tree() -> void:
	_export = AmazonIapExport.new()
	add_export_plugin(_export)


func _exit_tree() -> void:
	remove_export_plugin(_export)
	_export = null


class AmazonIapExport:
	extends EditorExportPlugin

	## The same version as in the plugin's own build.gradle.
	const SDK := "com.amazon.device:amazon-appstore-sdk:3.0.9"

	func _get_name() -> String:
		return "AmazonIap"

	func _supports_platform(platform: EditorExportPlatform) -> bool:
		return platform is EditorExportPlatformAndroid

	## Paths are relative to res://addons/.
	func _get_android_libraries(_platform: EditorExportPlatform, _debug: bool) -> PackedStringArray:
		return PackedStringArray(["amazon_iap/bin/amazon-iap.aar"] if for_amazon() else [])

	func _get_android_dependencies(_platform: EditorExportPlatform, _debug: bool) -> PackedStringArray:
		return PackedStringArray([SDK] if for_amazon() else [])

	func for_amazon() -> bool:
		var preset := get_export_preset()
		if preset == null:
			return false
		for feature in preset.get_custom_features().split(","):
			if feature.strip_edges() == "amazon":
				return true
		return false
