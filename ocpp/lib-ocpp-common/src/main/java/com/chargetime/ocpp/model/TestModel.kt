//package com.chargetime.ocpp.model
//
//import java.time.ZonedDateTime
//import javax.xml.bind.annotation.XmlElement
//
///*
//ChargeTime.eu - Java-OCA-OCPP
//Copyright (C) 2015-2016 Thomas Volden <tv@chargetime.eu>
//Copyright (C) 2019 Kevin Raddatz <kevin.raddatz@valtech-mobility.com>
//
//MIT License
//
//Copyright (C) 2016-2018 Thomas Volden
//Copyright (C) 2019 Kevin Raddatz <kevin.raddatz@valtech-mobility.com>
//
//Permission is hereby granted, free of charge, to any person obtaining a copy
//of this software and associated documentation files (the "Software"), to deal
//in the Software without restriction, including without limitation the rights
//to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
//copies of the Software, and to permit persons to whom the Software is
//furnished to do so, subject to the following conditions:
//
//The above copyright notice and this permission notice shall be included in all
//copies or substantial portions of the Software.
//
//THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
//IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
//FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
//AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
//LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
//OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
//SOFTWARE.
//*/
///** Test model used to check conversion of different field types. Used for tests.  */
//@XmlRootElement
//class TestModel {
//    @set:XmlElement
//    var stringTest: String? = null
//
//    @set:XmlElement
//    var calendarTest: ZonedDateTime? = null
//
//    @set:XmlElement
//    var integerTest: Int? = null
//
//    @set:XmlElement
//    var intTest: Int = 0
//
//    @set:XmlElement
//    var longTest: Long? = null
//
//    @set:XmlElement
//    var genericLongTest: Long = 0
//
//    @set:XmlElement
//    var doubleTest: Double? = null
//
//    @set:XmlElement
//    var genericDoubleTest: Double = 0.0
//
//    @set:XmlElement
//    var booleanTest: Boolean? = null
//
//    @set:XmlElement
//    var isGenericBoleanTest: Boolean = false
//
//    @set:XmlElement
//    var objectTest: TestModel? = null
//
//    @set:XmlElement
//    var arrayTest: Array<Int?>?
//}
