package ai.oneagent.data

import kotlinx.coroutines.flow.Flow

interface AudioRecorder {
    fun startRecording(): Flow<ShortArray>
    fun stopRecording()
}
