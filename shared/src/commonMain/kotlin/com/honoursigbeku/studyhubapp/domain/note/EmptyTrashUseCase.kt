package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds

class EmptyTrashUseCase(
    private val noteRepository: NoteRepository,
) {
    suspend operator fun invoke(): DomainResult<Unit> =
        noteRepository.emptyTrash(SystemFolderIds.trashFolderId)
}
