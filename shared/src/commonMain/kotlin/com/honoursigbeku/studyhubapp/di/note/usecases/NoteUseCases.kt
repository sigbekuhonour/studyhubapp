package com.honoursigbeku.studyhubapp.di.note.usecases

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.note.CreateNoteUseCase
import com.honoursigbeku.studyhubapp.domain.note.DeleteNotePermanentlyUseCase
import com.honoursigbeku.studyhubapp.domain.note.EmptyTrashUseCase
import com.honoursigbeku.studyhubapp.domain.note.MoveNoteToFolderUseCase
import com.honoursigbeku.studyhubapp.domain.note.MoveNoteToTrashUseCase
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.note.RestoreNoteUseCase
import com.honoursigbeku.studyhubapp.domain.note.SaveNoteUseCase
import com.honoursigbeku.studyhubapp.domain.note.TogglePinNoteUseCase

class NoteUseCases(
    noteRepository: NoteRepository,
    folderRepository: FolderRepository,
    idGenerator: IdGenerator,
    clockProvider: ClockProvider,
) {
    val createNote: CreateNoteUseCase = CreateNoteUseCase(
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val saveNote: SaveNoteUseCase = SaveNoteUseCase(
        noteRepository = noteRepository,
        clockProvider = clockProvider,
    )

    val togglePinNote: TogglePinNoteUseCase = TogglePinNoteUseCase(
        noteRepository = noteRepository,
        clockProvider = clockProvider,
    )

    val moveNoteToFolder: MoveNoteToFolderUseCase = MoveNoteToFolderUseCase(
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )

    val moveNoteToTrash: MoveNoteToTrashUseCase = MoveNoteToTrashUseCase(
        noteRepository = noteRepository,
        clockProvider = clockProvider,
    )

    val restoreNote: RestoreNoteUseCase = RestoreNoteUseCase(
        noteRepository = noteRepository,
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )

    val deleteNotePermanently: DeleteNotePermanentlyUseCase = DeleteNotePermanentlyUseCase(
        noteRepository = noteRepository,
    )

    val emptyTrash: EmptyTrashUseCase = EmptyTrashUseCase(
        noteRepository = noteRepository,
    )
}
