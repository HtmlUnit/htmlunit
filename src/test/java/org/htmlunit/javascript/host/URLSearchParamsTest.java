/*
 * Copyright (c) 2002-2027 Gargoyle Software Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.htmlunit.javascript.host;

import org.htmlunit.WebDriverTestCase;
import org.htmlunit.junit.annotation.Alerts;
import org.htmlunit.junit.annotation.HtmlUnitNYI;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link URLSearchParams}.
 *
 * @author Ronald Brill
 * @author cd alexndr
 * @author Lai Quang Duong
 * @author Felipe Rocha
 */
public class URLSearchParamsTest extends WebDriverTestCase {

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"foo=1&bar=2", ""})
    public void ctor() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        log(new URLSearchParams('?foo=1&bar=2'));\n"
            + "        log(new URLSearchParams());\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"",
             "Failed to construct 'URLSearchParams': The provided value cannot be converted to a sequence",
             "foo=1&bar=2&null=null",
             "Failed to construct 'URLSearchParams': Sequence initializer must only contain pair elements",
             "a%2Cb=1%2C2%2C3",
             "Failed to construct 'URLSearchParams': The object must have a callable @@iterator property"})
    public void ctorArray() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        log(new URLSearchParams(Array(0)));\n"
            + "        try {\n"
            + "          new URLSearchParams(Array(1));\n"
            + "        } catch (ex) {\n"
            + "          log(\"Failed to construct 'URLSearchParams': "
                                + "The provided value cannot be converted to a sequence\");\n"
            + "        }\n"
            + "\n"
            + "        log(new URLSearchParams([\n"
            + "          ['foo', '1'],\n"
            + "          ['bar', '2'],\n"
            + "          [null, null],\n"
            + "        ]));\n"
            + "\n"
            + "        try {\n"
            + "          new URLSearchParams([\n"
            + "            ['foo', '1', '2'],\n"
            + "          ]);\n"
            + "        } catch (ex) {\n"
            + "          log(\"Failed to construct 'URLSearchParams': "
                                + "Sequence initializer must only contain pair elements\");\n"
            + "        }\n"
            + "\n"
            + "        log(new URLSearchParams([\n"
            + "          [\n"
            + "            ['a', 'b'],\n"
            + "            ['1', '2', '3']\n"
            + "          ],\n"
            + "        ]));\n"
            + "\n"
            + "        try {\n"
            + "          new URLSearchParams([\n"
            + "            {'foo': 1},\n"
            + "            {'bar': 2},\n"
            + "          ]);\n"
            + "        } catch (ex) {\n"
            + "          log(\"Failed to construct 'URLSearchParams': "
                                + "The object must have a callable @@iterator property\");\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"foo=1&bar=2", "foo=%5Bobject+Object%5D&bar=3"})
    public void ctorObject() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        log(new URLSearchParams({\n"
            + "          foo: '1',\n"
            + "          bar: '2'\n"
            + "        }));\n"
            + "\n"
            + "        log(new URLSearchParams({\n"
            + "          'foo': {\n"
            + "            'x': '1',\n"
            + "            'y': '2'\n"
            + "          },\n"
            + "          'bar': '3',\n"
            + "        }))\n;"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"foo=1&bar=%5Bobject+Object%5D&foobar=4%2C5%2C6",
             "foo=1&bar=2", "foo=1&bar=2",
             "Failed to construct 'URLSearchParams': Iterator object must be an object",
             "Failed to construct 'URLSearchParams': @@iterator must be a callable",
             "Failed to construct 'URLSearchParams': Expected next() function on iterator",
             "foo=1&bar=2",
             "Failed to construct 'URLSearchParams': The provided value cannot be converted to a sequence"})
    public void ctorIterable() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var map = new Map();\n"
            + "        map.set('foo', 1);\n"
            + "        map.set('bar', {\n"
            + "          'x': 1,\n"
            + "          'y': 2,\n"
            + "        });\n"
            + "        map.set('foobar', [4, 5, 6]);\n"
            + "        log(new URLSearchParams(map));\n"
            + "\n"
            + "        var formData = new FormData();\n"
            + "        formData.append('foo', '1');\n"
            + "        formData.append('bar', '2');\n"
            + "        log(new URLSearchParams(formData));\n"
            + "\n"
            + "        var searchParams = new URLSearchParams('foo=1&bar=2');\n"
            + "        log(new URLSearchParams(searchParams));\n"
            + "\n"
            + "        try {\n"
            + "          var brokenIterable = {};\n"
            + "          brokenIterable[Symbol.iterator] = function (){};\n"
            + "          new URLSearchParams(brokenIterable);\n"
            + "        } catch (ex) {\n"
            + "          log(\"Failed to construct 'URLSearchParams': Iterator object must be an object\");\n"
            + "        }\n"
            + "\n"
            + "        try {\n"
            + "          var brokenIterable = {};\n"
            + "          brokenIterable[Symbol.iterator] = 1;\n"
            + "          new URLSearchParams(brokenIterable);\n"
            + "        } catch (ex) {\n"
            + "          log(\"Failed to construct 'URLSearchParams': @@iterator must be a callable\");\n"
            + "        }\n"
            + "\n"
            + "        try {\n"
            + "          var brokenIterable = {};\n"
            + "          brokenIterable[Symbol.iterator] = function (){ return {} };\n"
            + "          new URLSearchParams(brokenIterable);\n"
            + "        } catch (ex) {\n"
            + "          log(\"Failed to construct 'URLSearchParams': Expected next() function on iterator\");\n"
            + "        }\n"
            + "\n"
            + "        var generatorObject = (function* () {\n"
            + "          yield ['foo', 1];\n"
            + "          yield ['bar', 2];\n"
            + "        })();\n"
            + "        log(new URLSearchParams(generatorObject));\n"
            + "\n"
            + "        try {\n"
            + "          var generatorObject = (function* () {\n"
            + "            yield 1;\n"
            + "            yield 2;\n"
            + "          })();\n"
            + "          new URLSearchParams(generatorObject);\n"
            + "        } catch (ex) {\n"
            + "          log(\"Failed to construct 'URLSearchParams': "
                                + "The provided value cannot be converted to a sequence\");\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "foo=1&bar=2", "q=Html+Unit&unml=%C3%A4%C3%9C", "q=HtmlUnit&u=%3F%3F"})
    public void string() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        log(new URLSearchParams());\n"
            + "        log(new URLSearchParams('?foo=1&bar=2'));\n"

            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append('q', 'Html Unit');\n"
            + "        searchParams.append('unml', '\u00E4\u00DC');\n"
            + "        log(searchParams);\n"

            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append('q', 'HtmlUnit');\n"
            + "        searchParams.append('u', '\u043B\u0189');\n"
            + "        log(searchParams);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"=emptyKey", "null=nullKey", "undefined=undefinedKey"})
    public void stringKeys() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append('', 'emptyKey');\n"
            + "        log(searchParams);\n"

            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append(null, 'nullKey');\n"
            + "        log(searchParams);\n"

            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append(undefined, 'undefinedKey');\n"
            + "        log(searchParams);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"emptyValue=", "nullValue=null", "undefinedValue=undefined"})
    public void stringValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append('emptyValue', '');\n"
            + "        log(searchParams);\n"

            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append('nullValue', null);\n"
            + "        log(searchParams);\n"

            + "        searchParams = new URLSearchParams();\n"
            + "        searchParams.append('undefinedValue', undefined);\n"
            + "        log(searchParams);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts("TypeError")
    @HtmlUnitNYI(CHROME = "noValue=undefined",
            EDGE = "noValue=undefined",
            FF = "noValue=undefined",
            FF_ESR = "noValue=undefined")
    public void stringMissingParam() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        try {\n"
            + "          searchParams = new URLSearchParams();\n"
            + "          searchParams.append('noValue');\n"
            + "          log(searchParams);\n"
            + "        } catch(e) { logEx(e); }\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key=value", "key=value&empty-key=undefined",
             "key=value&empty-key=undefined&key=overwrite",
             "key=value&empty-key=undefined&key=overwrite&key-null=null"})
    public void append() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams();\n"
            + "        param.append('key', 'value');\n"
            + "        log(param);\n"
            + "        param.append('empty-key', undefined);\n"
            + "        log(param);\n"
            + "        param.append('key', 'overwrite');\n"
            + "        log(param);\n"
            + "        param.append('key-null', null);\n"
            + "        log(param);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"%3Fkey%3D%26=value", "true",
             "%3Fkey%3D%26=value&url=http%3A%2F%2Ffoo.com%2F%3Fx%3D1%26y%3D2%26z%3D3",
             "http://foo.com/?x=1&y=2&z=3"})
    public void appendSpecialChars() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html>\n"
                + "<head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      if (self.URLSearchParams) {\n"
                + "        var param = new URLSearchParams();\n"
                + "        param.append('?key=&', 'value');\n"
                + "        log(param);\n"
                + "        log(param.has('?key=&'));\n"
                + "        param.append('url', 'http://foo.com/?x=1&y=2&z=3');\n"
                + "        log(param);\n"
                + "        log(param.get('url'));\n"
                + "      }\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body>\n"
                + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key=value", "key=value&empty-key=undefined",
             "key=value&empty-key=undefined&key=overwrite",
             "key=value&empty-key=undefined&key=overwrite&key-null=null",
             "http://test.com/p?key=value&empty-key=undefined&key=overwrite&key-null=null"})
    public void appendFromUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var url = new URL('http://test.com/p');\n"
            + "        var param = url.searchParams;\n"
            + "        param.append('key', 'value');\n"
            + "        log(param);\n"
            + "        param.append('empty-key', undefined);\n"
            + "        log(param);\n"
            + "        param.append('key', 'overwrite');\n"
            + "        log(param);\n"
            + "        param.append('key-null', null);\n"
            + "        log(param);\n"

            + "        log(url);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key2=val2&key2=val3", "", "", "", ""})
    public void delete() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=val2&key2=val3');\n"
            + "        param.delete('key1');\n"
            + "        log(param);\n"
            + "        param.delete('key2');\n"
            + "        log(param);\n"
            + "        param.delete('key3');\n"
            + "        log(param);\n"
            + "        param.delete(undefined);\n"
            + "        log(param);\n"
            + "        param.delete(null);\n"
            + "        log(param);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key2=val2&key2=val3", "", "", "", "", "http://test.com/p"})
    public void deleteFromUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var url = new URL('http://test.com/p?key1=val1&key2=val2&key2=val3');\n"
            + "        var param = url.searchParams;\n"
            + "        param.delete('key1');\n"
            + "        log(param);\n"
            + "        param.delete('key2');\n"
            + "        log(param);\n"
            + "        param.delete('key3');\n"
            + "        log(param);\n"
            + "        param.delete(undefined);\n"
            + "        log(param);\n"
            + "        param.delete(null);\n"
            + "        log(param);\n"

            + "        log(url);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key+1=val1&key2=val2", "http://test.com/p?key%201=val1&key2=val2",
             "key2=val2", "http://test.com/p?key2=val2"})
    public void deleteFromUrlSpecialChars() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var url = new URL('http://test.com/p?key 1=val1&key2=val2');\n"
            + "        var param = url.searchParams;\n"
            + "        log(param);\n"
            + "        log(url);\n"

            + "        param.delete('key 1');\n"
            + "        log(param);\n"
            + "        log(url);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"val1", "val2", "null", "null", "null"})
    public void get() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=val2&key1=val3');\n"
            + "        log(param.get('key1'));\n"
            + "        log(param.get('key2'));\n"
            + "        log(param.get('key3'));\n"
            + "        log(param.get(undefined));\n"
            + "        log(param.get(null));\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true", "false", "false", "false"})
    public void has() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=val2&key1=val3');\n"
            + "        log(param.has('key1'));\n"
            + "        log(param.has('key2'));\n"
            + "        log(param.has('key3'));\n"
            + "        log(param.has(undefined));\n"
            + "        log(param.has(null));\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"val1,val3", "val2", "", "", ""})
    public void getAll() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=val2&key1=val3');\n"
            + "        log(param.getAll('key1'));\n"
            + "        log(param.getAll('key2'));\n"
            + "        log(param.getAll('key3'));\n"
            + "        log(param.getAll(undefined));\n"
            + "        log(param.getAll(null));\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key1=val1&key2=val2&key2=val3&key4=val4",
             "key1=new1&key2=val2&key2=val3&key4=val4",
             "key1=new1&key2=new2&key4=val4",
             "key1=new1&key2=new2&key4=val4&key3=undefined",
             "key1=new1&key2=new2&key4=null&key3=undefined"})
    public void set() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=val2&key2=val3');\n"
            + "        param.set('key4', 'val4');\n"
            + "        log(param);\n"
            + "        param.set('key1', 'new1');\n"
            + "        log(param);\n"
            + "        param.set('key2', 'new2');\n"
            + "        log(param);\n"
            + "        param.set('key3', undefined);\n"
            + "        log(param);\n"
            + "        param.set('key4', null);\n"
            + "        log(param);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }


    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key1=val1&key2=val2&key2=val3&key4=val4",
             "key1=new1&key2=val2&key2=val3&key4=val4",
             "key1=new1&key2=new2&key4=val4",
             "key1=new1&key2=new2&key4=val4&key3=undefined",
             "key1=new1&key2=new2&key4=null&key3=undefined",
             "http://test.com/p?key1=new1&key2=new2&key4=null&key3=undefined"})
    public void setFromUrl() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var url = new URL('http://test.com/p?key1=val1&key2=val2&key2=val3');\n"
            + "        var param = url.searchParams;\n"
            + "        param.set('key4', 'val4');\n"
            + "        log(param);\n"
            + "        param.set('key1', 'new1');\n"
            + "        log(param);\n"
            + "        param.set('key2', 'new2');\n"
            + "        log(param);\n"
            + "        param.set('key3', undefined);\n"
            + "        log(param);\n"
            + "        param.set('key4', null);\n"
            + "        log(param);\n"

            + "        log(url);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"function keys() { [native code] }", "[object URLSearchParams Iterator]",
             "key1", "key2", "key1", "", "true"})
    public void keys() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=&key1=val3&=val4');\n"

            + "        log(param.keys);\n"
            + "        var iter = param.keys();\n"
            + "        log(iter);\n"

            + "        var entry = iter.next().value;\n"
            + "        log(entry);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry);\n"

            + "        log(iter.next().done);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"function values() { [native code] }", "[object URLSearchParams Iterator]",
             "val1", "", "val3", "val4", "true"})
    public void values() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=&key1=val3&=val4');\n"

            + "        log(param.values);\n"
            + "        var iter = param.values();\n"
            + "        log(iter);\n"

            + "        var entry = iter.next().value;\n"
            + "        log(entry);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry);\n"

            + "        log(iter.next().done);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"val1", "", "val3", "val4"})
    public void valuesForOf() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=&key1=val3&=val4');\n"

            + "        for (var i of param.values()) {\n"
            + "          log(i);\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key1-val1", "key2-val2", "key3-val3",
             "key1-val1", "key3-val3",
             "key2-val2", "key3-val3"})
    public void forEach() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
                + "<head>\n"
                + "  <script>\n"
                + LOG_TITLE_FUNCTION
                + "    function test() {\n"
                + "      if (self.URLSearchParams) {\n"
                + "        var param = new URLSearchParams('key1=val1&key2=val2&key3=val3');\n"
                + "        param.forEach((value, key) => {\n"
                + "          log(key + '-' + value);\n"
                + "        });\n"
                + "        param.forEach((value, key) => {\n"
                + "          log(key + '-' + value);\n"
                + "          if (value == 'val1' || value == 'val2') {\n"
                + "            param.delete(key);\n"
                + "          }\n"
                + "        });\n"
                + "        param.forEach((value, key) => {\n"
                + "          log(key + '-' + value);\n"
                + "        });\n"
                + "      }\n"
                + "    }\n"
                + "  </script>\n"
                + "</head>\n"
                + "<body onload='test()'>\n"
                + "</body>\n"
                + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"TypeError", "TypeError"})
    public void forEachWrongParam() throws Exception {
        final String html = DOCTYPE_HTML
                + "<html><head><script>\n"
                + LOG_TITLE_FUNCTION
                + "function test() {\n"
                + "  if (self.URLSearchParams) {\n"
                + "    var param = new URLSearchParams('key1=val1&key2=val2&key3=val3');\n"
                + "    try {\n"
                + "      param.forEach();\n"
                + "    } catch(e) { logEx(e); }\n"
                + "    try {\n"
                + "      param.forEach('wrong');\n"
                + "    } catch(e) { logEx(e); }\n"
                + "  }\n"
                + "}\n"
                + "</script></head><body onload='test()'>\n"
                + "  <div id='d1' class=' a b \t c \n d \u000B e \u000C f \r g'></div>\n"
                + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "function entries() { [native code] }", "[object URLSearchParams Iterator]",
             "key1-val1", "key2-", "key1-val3", "-val4", "true"})
    public void entries() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=&key1=val3&=val4');\n"

            + "        log(param[Symbol.iterator] === param.entries);\n"

            + "        log(param.entries);\n"

            + "        var iter = param.entries();\n"
            + "        log(iter);\n"

            + "        var entry = iter.next().value;\n"
            + "        log(entry[0] + '-' + entry[1]);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry[0] + '-' + entry[1]);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry[0] + '-' + entry[1]);\n"
            + "        entry = iter.next().value;\n"
            + "        log(entry[0] + '-' + entry[1]);\n"

            + "        log(iter.next().done);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"key1,val1", "key2,", "key1,val3", ",val4"})
    public void entriesForOf() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=&key1=val3&=val4');\n"

            + "        for (var i of param.entries()) {\n"
            + "          log(i);\n"
            + "        }\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"4", "0", "1"})
    public void size() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"
            + "        var param = new URLSearchParams('key1=val1&key2=&key1=val3&=val4');\n"
            + "        log(param.size);\n"

            + "        param = new URLSearchParams('');\n"
            + "        log(param.size);\n"

            + "        param = new URLSearchParams('key1=val1');\n"
            + "        log(param.size);\n"
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"function URLSearchParams() { [native code] }",
             "function URLSearchParams() { [native code] }",
             "function URLSearchParams() { [native code] }",
             "key1=val1", "key1=val1", "key1=val1"})
    public void testToString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><body>\n"
            + "<script>\n"
            + LOG_TITLE_FUNCTION
            + "  if (self.URLSearchParams) {\n"
            + "    log(URLSearchParams);\n"
            + "    log('' + URLSearchParams);\n"
            + "    log(URLSearchParams.toString());\n"

            + "    var p = new URLSearchParams('key1=val1');\n"
            + "    log(p);\n"
            + "    log('' + p);\n"
            + "    log(p.toString());\n"
            + "  }"
            + "</script>\n"
            + "</body></html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that parameters with an '=' sign but no value, parameters with no '=' at all,
     * and an empty key all return empty string "" not null.
     * Relates to the dead-code branch in splitQueryParameter where value could be null.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"", "", "", "1",
             "", "", "", "1",
             "1", "1", "1", "1"})
    public void emptyValues() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"

            // 'key=' - key with = but empty value
            + "        var p = new URLSearchParams('key=');\n"
            + "        log(p.get('key'));\n"             // expect ""
            + "        log(p.getAll('key')[0]);\n"        // expect ""
            + "        log('' + p.get('key'));\n"         // must NOT be "null"
            + "        log(p.size);\n"                    // expect 1, not 0

            // 'key' - key with no = at all
            + "        p = new URLSearchParams('key');\n"
            + "        log(p.get('key'));\n"              // expect ""
            + "        log(p.getAll('key')[0]);\n"        // expect ""
            + "        log('' + p.get('key'));\n"         // must NOT be "null"
            + "        log(p.size);\n"                    // expect 1, not 0

            // verify size=1 for each of the above independently
            + "        log(new URLSearchParams('key=').size);\n"         // 1
            + "        log(new URLSearchParams('key').size);\n"          // 1
            + "        log(new URLSearchParams('=val').size);\n"         // 1
            + "        log(new URLSearchParams('=').size);\n"            // 1
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Tests that get() on a param parsed from a no-equals string never returns the
     * string "null" — i.e. that the value is truly empty string, not a null reference
     * that gets stringified.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"true", "true", "0", "0"})
    public void emptyValueIsEmptyString() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      if (self.URLSearchParams) {\n"

            // 'key=' should yield value === "" (strictly), not null
            + "        var p1 = new URLSearchParams('key=');\n"
            + "        log(p1.get('key') === '');\n"     // true, NOT null

            // 'key' (no equals) should also yield value === ""
            + "        var p2 = new URLSearchParams('key');\n"
            + "        log(p2.get('key') === '');\n"     // true, NOT null

            // empty string value has length 0
            + "        log(p1.get('key').length);\n"     // 0
            + "        log(p2.get('key').length);\n"     // 0, would NPE if null
            + "      }\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * A '%' that is not followed by two hex digits is not an escape sequence and is kept.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"x=100%25", "50%off", "%zz", "%4", "%A", "e", "100%", "?q=100%25&r=5%25"})
    public void percentWithoutHexDigits() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log(new URLSearchParams('x=100%'));\n"

            + "      var params = new URLSearchParams('a=50%off&b=%zz&c=%4&d=%%41&%=e');\n"
            + "      log(params.get('a'));\n"
            + "      log(params.get('b'));\n"
            + "      log(params.get('c'));\n"
            + "      log(params.get('d'));\n"
            + "      log(params.get('%'));\n"

            + "      var url = new URL('http://localhost/?q=100%');\n"
            + "      log(url.searchParams.get('q'));\n"
            + "      url.searchParams.append('r', '5%');\n"
            + "      log(url.search);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"q=%C3%A4%E2%82%AC&%C3%BC=%E2%82%AC%F0%9F%98%80", "true", "true"})
    public void notEncodedNonAsciiChars() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var params = new URLSearchParams('q=\\u00E4\\u20AC&\\u00FC=%E2%82%AC\\uD83D\\uDE00');\n"
            + "      log(params);\n"
            + "      log(params.get('q') === '\\u00E4\\u20AC');\n"
            + "      log(params.get('\\u00FC') === '\\u20AC\\uD83D\\uDE00');\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Unpaired surrogates are replaced by U+FFFD.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"a=%EF%BF%BD", "true", "a=x%EF%BF%BDy", "a=%EF%BF%BD%EF%BF%BD", "%EF%BF%BD=1", "a=%EF%BF%BDA",
             "a=%F0%9F%98%80", "a=%EF%BF%BD", "a=%EF%BF%BD"})
    public void unpairedSurrogates() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      log(new URLSearchParams('a=\\uD800'));\n"
            + "      log(new URLSearchParams('a=\\uD800').get('a') === '\\uFFFD');\n"
            + "      log(new URLSearchParams('a=x\\uDC00y'));\n"
            + "      log(new URLSearchParams('a=\\uDE00\\uD83D'));\n"
            + "      log(new URLSearchParams('\\uD800=1'));\n"
            + "      log(new URLSearchParams('a=\\uD800%41'));\n"
            + "      log(new URLSearchParams('a=\\uD83D\\uDE00'));\n"
            + "      log(new URLSearchParams([['a', '\\uD800']]));\n"
            + "      log(new URLSearchParams({a: '\\uD800'}));\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * Unpaired surrogates are replaced by U+FFFD, also in the names used for the lookup.
     * @throws Exception if an error occurs
     */
    @Test
    @Alerts({"a=%EF%BF%BD&%EF%BF%BD=b", "true", "true", "b", "1", "a=%EF%BF%BD&%EF%BF%BD=x%EF%BF%BD", "a=%EF%BF%BD"})
    public void unpairedSurrogatesMethods() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html>\n"
            + "<head>\n"
            + "  <script>\n"
            + LOG_TITLE_FUNCTION
            + "    function test() {\n"
            + "      var params = new URLSearchParams();\n"
            + "      params.append('a', '\\uD800');\n"
            + "      params.append('\\uDC00', 'b');\n"
            + "      log(params);\n"
            + "      log(params.get('a') === '\\uFFFD');\n"
            + "      log(params.has('\\uD800'));\n"
            + "      log(params.get('\\uD800'));\n"
            + "      log(params.getAll('\\uD800').length);\n"
            + "      params.set('\\uD800', 'x\\uDC00');\n"
            + "      log(params);\n"
            + "      params.delete('\\uD800');\n"
            + "      log(params);\n"
            + "    }\n"
            + "  </script>\n"
            + "</head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"undefined", "undefined", "b=2", "undefined", "", "TypeError"})
    public void deleteReturnValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var params = new URLSearchParams('a=1&b=2&a=3');\n"
            + "    log(params.delete('a'));\n"
            + "    log(params.delete('unknown'));\n"
            + "    log(params);\n"
            + "    log(params.delete('b'));\n"
            + "    log(params);\n"
            + "    try { params.delete(); log('ok'); } catch(e) { logEx(e) }\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"a=1&b=2&a=4", "a=1&b=2&a=4", "b=2&a=4", "b=2"})
    public void deleteWithValue() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var params = new URLSearchParams('a=1&b=2&a=3&a=4');\n"
            + "    params.delete('a', '3');\n"
            + "    log(params);\n"
            + "    params.delete('a', 'unknown');\n"
            + "    log(params);\n"
            + "    params.delete('a', 1);\n"
            + "    log(params);\n"
            + "    params.delete('a', undefined);\n"
            + "    log(params);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "a=1&b=2", "true", "function", "true", "undefined"})
    public void deleteOperator() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var params = new URLSearchParams('a=1&b=2');\n"
            + "    log(delete params.a);\n"
            + "    log(params);\n"
            + "    log(delete params.get);\n"
            + "    log(typeof params.get);\n"
            + "    params.own = 'x';\n"
            + "    log(delete params.own);\n"
            + "    log(params.own);\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }

    /**
     * @throws Exception if the test fails
     */
    @Test
    @Alerts({"true", "object false", "true", "object false", "true", "object true", "true",
                "object false", "true", "1 a true"})
    public void forEachThisArgPrimitive() throws Exception {
        final String html = DOCTYPE_HTML
            + "<html><head><script>\n"
            + LOG_TITLE_FUNCTION
            + "  function test() {\n"
            + "    var obj = new URLSearchParams('a=1');\n"
            + "    for (var receiver of [5, 'a', null, {}]) {\n"
            + "      obj.forEach(function() { 'use strict'; log(this === receiver); }, receiver);\n"
            + "      obj.forEach(function() { log(typeof this + ' ' + (this === window)); }, receiver);\n"
            + "    }\n"
            + "    obj.forEach(function() { log(this === window); });\n"
            + "    obj.forEach(function(value, name, o) { log(value + ' ' + name + ' ' + (o === obj)); });\n"
            + "  }\n"
            + "</script></head>\n"
            + "<body onload='test()'>\n"
            + "</body>\n"
            + "</html>";

        loadPageVerifyTitle2(html);
    }
}
