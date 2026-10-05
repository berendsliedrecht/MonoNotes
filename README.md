# MonoNotes

A notes app for the Mudita Kompakt, built with MMD (Mudita Mindful Design). It shows on your launcher as "Notes". Notes are plain text or checklists with tickable items; there are no accounts, no sync, no permissions, and nothing ever leaves the device.

<p align="center">
  <img src="docs/notes.png" width="30%" alt="Notes list showing checklist progress and a text note preview">
  <img src="docs/checklist.png" width="30%" alt="Checklist editor with a ticked item struck through and an add item row">
</p>

## What it does

The list shows every note with its title, a preview line for text notes, and progress like "2/5 done" for checklists, sorted by last edit. The plus button creates a note, the magnifier searches titles and contents. In the editor you write free text, or tap the checklist icon to turn the note into a checklist (each line becomes an item); the same icon turns it back. Items are ticked with a tap and struck through, and new ones are added at the bottom. Everything saves automatically when you leave a note, and empty notes are discarded instead of cluttering the list.

## Install

Download the latest APK from the [releases page](../../releases) and sideload it,
or build from source:

    ./gradlew installDebug

## Structure

- `MainActivity.kt` - switches between the list and the editor
- `NotesViewModel.kt` - note state, loading and saving
- `data/NotesStore.kt` - all notes in one JSON file in app-private storage
- `ui/ListScreen.kt` - note list with search and the new-note button
- `ui/EditorScreen.kt` - text and checklist editing, delete confirmation
- `ui/Components.kt` - dotted divider, outlined add button, shared styling

## Support

If you find this app useful, consider [sponsoring me](https://github.com/sponsors/berendsliedrecht).

## License

[MIT](LICENSE)
