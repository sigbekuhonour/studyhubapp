package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.data.dao.FlashcardDao
import com.honoursigbeku.studyhubapp.data.mapper.FlashcardEntityMapper
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.flashcard.Flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineFlashcardRepository(
    private val flashcardDao: FlashcardDao,
) : FlashcardRepository {

    override fun observeFlashcardsForNote(noteId: NoteId): Flow<List<Flashcard>> =
        flashcardDao.observeFlashcardsForNote(noteId.value).map { entities ->
            entities.map { entity -> unwrapOrThrowStorageException(FlashcardEntityMapper.toDomain(entity)) }
        }

    override fun observeFlashcardCount(noteId: NoteId): Flow<Int> =
        flashcardDao.observeFlashcardCount(noteId.value)

    override suspend fun getFlashcardById(flashcardId: FlashcardId): DomainResult<Flashcard?> =
        runStorageOperation {
            val entity = flashcardDao.getFlashcardById(flashcardId.value)
            if (entity == null) {
                DomainResult.Success(null)
            } else {
                FlashcardEntityMapper.toDomain(entity)
            }
        }

    override suspend fun upsertFlashcard(flashcard: Flashcard): DomainResult<Unit> =
        runStorageOperation {
            flashcardDao.upsertFlashcard(FlashcardEntityMapper.toEntity(flashcard))
            DomainResult.Success(Unit)
        }

    override suspend fun deleteFlashcard(flashcardId: FlashcardId): DomainResult<Unit> =
        runStorageOperation {
            flashcardDao.deleteFlashcard(flashcardId.value)
            DomainResult.Success(Unit)
        }
}
