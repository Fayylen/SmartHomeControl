package com.example.androidlabs.main

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.VideoView
import androidx.fragment.app.Fragment
import com.example.androidlabs.R

class DomofonFragment : Fragment() {

    private var videoView: VideoView? = null
    private var btnPlayAudio: ImageButton? = null
    private var btnStopVideo: ImageButton? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isAudioPlaying = false
    private var isVideoPlaying = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_domofon, container, false)
        videoView = view.findViewById(R.id.videoView)
        btnPlayAudio = view.findViewById(R.id.btnPlayAudio)
        btnStopVideo = view.findViewById(R.id.btnStopVideo)


        val videoUri = Uri.parse("android.resource://${requireContext().packageName}/${R.raw.domofon_video}")
        videoView?.setVideoURI(videoUri)
        videoView?.setOnPreparedListener {
            it.isLooping = true
            it.setVolume(0f, 0f)
            videoView?.start()
        }


        val audioUri = Uri.parse("android.resource://${requireContext().packageName}/${R.raw.domofon_audio}")
        mediaPlayer = MediaPlayer.create(requireContext(), audioUri)


        btnPlayAudio?.setOnClickListener {
            if (!isAudioPlaying) {
                mediaPlayer?.start()
                isAudioPlaying = true
            }
        }

        btnStopVideo?.setOnClickListener {
            if (isVideoPlaying) {
                videoView?.pause()
                isVideoPlaying = false
            }
        }

        return view
    }

    override fun onDestroyView() {
        mediaPlayer?.release()
        videoView?.stopPlayback()
        super.onDestroyView()
    }
}
