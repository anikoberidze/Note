# ჩემი ჩანაწერები (Notes App)

Android აპლიკაცია, დაწერილი **Kotlin**-ზე, **MVVM** არქიტექტურით. აპლიკაცია საშუალებას აძლევს მომხმარებელს შექმნას, დაარედაქტიროს, წაშალოს და ფავორიტებში მონიშნოს ტექსტური ჩანაწერები, ასევე ხმამაღლა მოისმინოს ნებისმიერი ჩანაწერი.

## შინაარსი / ფუნქციონალი

- **მთავარი სია** — ყველა ჩანაწერის ჩვენება RecyclerView-ში (სათაური, ტექსტი, შექმნის თარიღი).
- **ჩანაწერის დამატება/რედაქტირება** — ცალკე ეკრანი სათაურისა და ტექსტისთვის.
- **წაშლა** — თითოეულ ჩანაწერს აქვს წაშლის ღილაკი.
- **ფავორიტები** — ვარსკვლავის ღილაკით ჩანაწერის მონიშვნა ფავორიტად და ცალკე მენიუს პუნქტი მხოლოდ ფავორიტების საჩვენებლად.
- **გვერდითი მენიუ (Navigation Drawer)** — სამი პუნქტი: „ყველა ჩანაწერი“, „ფავორიტები“, „აპლიკაციის შესახებ“.
- **ახალი ფუნქციონალი — Text-to-Speech (ტექსტიდან ხმაში გარდაქმნა)**: ყოველ ჩანაწერს აქვს „ხმამაღლა წაკითხვის“ ღილაკი, რომელიც Android-ის ჩაშენებული `TextToSpeech` API-ის მეშვეობით კითხულობს ჩანაწერის სათაურსა და შინაარსს ხმამაღლა. ეს ფუნქციონალი აქამდე გამოყენებული არ გვქონდა.

## ტექნიკური დეტალები

| კომპონენტი | გამოყენებული ტექნოლოგია |
|---|---|
| ენა | Kotlin |
| არქიტექტურა | MVVM (Model – View – ViewModel) |
| UI | XML layouts + **ViewBinding** (findViewById **არ** გამოიყენება) |
| ბაზა | **Room** (ლოკალური SQLite-ზე დაფუძნებული ბაზა) |
| ნავიგაცია | Android Jetpack **Navigation Component** + Navigation Drawer |
| ასინქრონულობა | Kotlin **Coroutines** + **Flow** / **LiveData** |
| სია | **RecyclerView** + `ListAdapter` + `DiffUtil` |
| ახალი ფუნქციონალი | `android.speech.tts.TextToSpeech` |

### არქიტექტურის სტრუქტურა (MVVM)

```
com.example.notesapp
├── data/                      # Model layer
│   ├── Note.kt                 — Room Entity
│   ├── NoteDao.kt               — Room DAO
│   ├── NoteDatabase.kt          — Room Database
│   └── NoteRepository.kt        — Repository (single source of truth)
│
├── ui/
│   ├── notes/                  # სიის ეკრანი (View + ViewModel)
│   │   ├── NotesListFragment.kt
│   │   ├── NotesViewModel.kt
│   │   └── NotesAdapter.kt
│   ├── addedit/                # დამატება/რედაქტირების ეკრანი
│   │   ├── AddEditNoteFragment.kt
│   │   └── AddEditViewModel.kt
│   └── about/
│       └── AboutFragment.kt
│
├── MainActivity.kt             # DrawerLayout + NavHostFragment
└── NotesApplication.kt         # Repository-ს singleton-ის მიწოდება
```

- **Model** (`data/`) — Room-ის ბაზა და Repository, პასუხისმგებელია მონაცემების შენახვა-წამოღებაზე.
- **View** (`ui/*/Fragment.kt`, `MainActivity.kt`) — მხოლოდ UI-ს ხატავს და ViewModel-ს ესმენა (observe) LiveData-ს საშუალებით. UI ელემენტებთან წვდომა ხდება მხოლოდ **ViewBinding**-ით.
- **ViewModel** (`ui/*/ViewModel.kt`) — შუამავალია View-სა და Model-ს შორის, ინახავს UI state-ს (configuration change-ის დროსაც), ბიზნეს-ლოგიკას უშვებს Coroutine-ებში.

## როგორ გავუშვათ

1. გახსენით პროექტი Android Studio-ში (`File > Open` → აირჩიეთ `NotesApp` საქაღალდე).
2. დაელოდეთ Gradle sync-ს (საჭიროა ინტერნეტი დამოკიდებულებების ჩამოსატვირთად).
3. გაუშვით ემულატორზე ან რეალურ მოწყობილობაზე (`minSdk 24`).

## მოთხოვნების შესაბამისობა

- [x] გვერდითი მენიუ (Navigation Drawer)
- [x] სია (RecyclerView)
- [x] MVVM არქიტექტურა
- [x] ბაზასთან კავშირი — Room
- [x] ახალი ფუნქციონალი — Text-to-Speech
- [x] README ფაილი
- [x] `findViewById` არ გამოიყენება — ყველგან ViewBinding-ია
