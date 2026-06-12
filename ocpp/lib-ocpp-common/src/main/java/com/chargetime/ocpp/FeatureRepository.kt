package com.chargetime.ocpp

/*
  ChargeTime.eu - Java-OCA-OCPP

  MIT License

  Copyright (C) 2016-2018 Thomas Volden <tv@chargetime.eu>

  Permission is hereby granted, free of charge, to any person obtaining a copy
  of this software and associated documentation files (the "Software"), to deal
  in the Software without restriction, including without limitation the rights
  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
  copies of the Software, and to permit persons to whom the Software is
  furnished to do so, subject to the following conditions:

  The above copyright notice and this permission notice shall be included in all
  copies or substantial portions of the Software.

  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
  SOFTWARE.
*/

import com.chargetime.ocpp.feature.Feature
import com.chargetime.ocpp.feature.profile.Profile
import com.chargetime.ocpp.model.Confirmation
import com.chargetime.ocpp.model.Request
import com.chargetime.ocpp.utilities.MoreObjects
import java.util.Optional

class FeatureRepository @JvmOverloads constructor(private val protocolVersion: ProtocolVersion? = ProtocolVersion.OCPP1_6) :
    IFeatureRepository {
    private val actionMap: MutableMap<String, Feature> = HashMap()
    private val classMap: MutableMap<Class<*>, Feature> = HashMap()
    override fun getProtocolVersion(): ProtocolVersion? {
        return protocolVersion
    }

    /**
     * Add [Profile] to support a group of features.
     * 
     * @param profile supported feature [Profile]
     * @see Profile
     */
    fun addFeatureProfile(profile: Profile) {
        profile.featureList?.forEach { feature ->
            addFeature(feature)
        }
    }

    /**
     * Add [Feature] to support.
     * 
     * @param feature supported [Feature].
     */
    fun addFeature(feature: Feature) {
        feature.action?.let { action ->
            actionMap[action] = feature
        }

        feature.getRequestType()?.let { requestType ->
            classMap[requestType] = feature
        }

        feature.getConfirmationType()?.let { confirmationType ->
            classMap[confirmationType] = feature
        }
    }

    /**
     * Search for supported features added with the addProfile. If no supported feature is found,
     * [Optional.empty] is returned
     * 
     * 
     * Can take multiple inputs: [String], search for the action name of the feature. [ ]/[Confirmation], search for a feature that matches. Anything else will return
     * [Optional.empty].
     * 
     * @param needle Object supports [String], [Request] or [Confirmation]
     * @return Optional of instance of the supported Feature
     */
    override fun findFeature(needle: Any): Optional<Feature> {
        if (needle is String) {
            return Optional.ofNullable(actionMap[needle])
        }

        if ((needle is Request) || (needle is Confirmation)) {
            return Optional.ofNullable(classMap[needle.javaClass])
        }

        return Optional.empty()
    }

    override fun toString(): String {
        return MoreObjects.toStringHelper(this::class.java)
            .add("protocolVersion", protocolVersion)
            .add("actionMap", actionMap)
            .add("classMap", classMap)
            .toString()
    }
}
